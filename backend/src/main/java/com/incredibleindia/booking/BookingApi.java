package com.incredibleindia.booking;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.*;
import java.util.*;

@RestController @RequestMapping("/api/auth")
class AuthApi {
 private final UserRepository users;private final PasswordEncoder passwords;private final JwtTokenService jwt;
 AuthApi(UserRepository u,PasswordEncoder p,JwtTokenService j){users=u;passwords=p;jwt=j;}
 record Register(@NotBlank @Size(max=120) String fullName,@NotBlank @Email String email,@NotBlank @Size(min=12,max=72) String password){}
 record Login(@NotBlank @Email String email,@NotBlank String password){}
 @PostMapping("/register") ResponseEntity<?> register(@Valid @RequestBody Register r){
  String email=r.email().trim().toLowerCase(Locale.ROOT);if(users.existsByEmail(email))throw new ResponseStatusException(HttpStatus.CONFLICT,"An account with this email already exists.");
  AppUser u=users.save(new AppUser(r.fullName().trim(),email,passwords.encode(r.password())));
  return ResponseEntity.status(201).body(Map.of("accessToken",jwt.issue(u),"tokenType","Bearer","user",Map.of("id",u.id(),"name",u.name(),"email",u.email(),"role",u.role())));
 }
 @PostMapping("/login") Map<String,Object> login(@Valid @RequestBody Login r){
  AppUser u=users.findByEmail(r.email().trim().toLowerCase(Locale.ROOT)).orElse(null);
  if(u==null||!u.enabled()||!passwords.matches(r.password(),u.hash()))throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Email or password is incorrect.");
  return Map.of("accessToken",jwt.issue(u),"tokenType","Bearer","user",Map.of("id",u.id(),"name",u.name(),"email",u.email(),"role",u.role()));
 }
}
@RestController @RequestMapping("/api/catalog")
class CatalogApi {
 private final ProductRepository products;CatalogApi(ProductRepository p){products=p;}
 record ProductView(UUID id,String name,String description,String type,String supplierName,BigDecimal unitPrice,String currency,int availableUnits){}
 @GetMapping("/products") List<ProductView> products(){return products.findAllByActiveTrueOrderByNameAsc().stream().map(p->new ProductView(p.id(),p.name(),p.description(),p.type().name(),p.supplierName(),p.price(),p.currency(),p.available())).toList();}
}
@Service
class RazorpayGateway {
 private final String keyId,keySecret,webhookSecret;private final RestClient http;
 RazorpayGateway(@Value("${app.razorpay.key-id:}") String id,@Value("${app.razorpay.key-secret:}") String secret,@Value("${app.razorpay.webhook-secret:}") String wh,@Value("${app.razorpay.base-url}") String base){
  keyId=id;keySecret=secret;webhookSecret=wh;http=RestClient.builder().baseUrl(base).defaultHeaders(h->{h.setBasicAuth(id,secret);h.setContentType(MediaType.APPLICATION_JSON);}).build();
 }
 record Order(String id,long amount,String currency){}
 Order create(BigDecimal amount,String currency,String receipt){
  if(keyId.isBlank()||keySecret.isBlank())throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,"Online payments are not configured yet.");
  long minor=amount.movePointRight(2).longValueExact();
  JsonNode n=http.post().uri("/orders").body(Map.of("amount",minor,"currency",currency,"receipt",receipt)).retrieve().body(JsonNode.class);
  return new Order(n.path("id").asText(),n.path("amount").asLong(),n.path("currency").asText());
 }
 boolean checkoutValid(String order,String payment,String signature){return safeEquals(hmac(keySecret,order+"|"+payment),signature);}
 boolean paymentCapturedForOrder(String paymentId,String orderId,BigDecimal expectedAmount){
  JsonNode payment=http.get().uri("/payments/{id}",paymentId).retrieve().body(JsonNode.class);
  return payment!=null && "captured".equals(payment.path("status").asText())
   && orderId.equals(payment.path("order_id").asText())
   && payment.path("amount").asLong(-1)==minorUnits(expectedAmount);
 }
 boolean webhookValid(String raw,String signature){return !webhookSecret.isBlank()&&safeEquals(hmac(webhookSecret,raw),signature);}
 long minorUnits(BigDecimal amount){return amount.movePointRight(2).longValueExact();}
 String keyId(){return keyId;}
 private String hmac(String secret,String body){
  try{Mac m=Mac.getInstance("HmacSHA256");m.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8),"HmacSHA256"));return HexFormat.of().formatHex(m.doFinal(body.getBytes(StandardCharsets.UTF_8)));}
  catch(Exception e){throw new IllegalStateException("Payment signature verification unavailable.",e);}
 }
 private boolean safeEquals(String a,String b){return a!=null&&b!=null&&MessageDigest.isEqual(a.getBytes(StandardCharsets.UTF_8),b.getBytes(StandardCharsets.UTF_8));}
}
@Service
class BookingOperations {
 private final UserRepository users;private final ProductRepository products;private final BookingRepository bookings;private final PaymentRepository payments;private final WebhookEventRepository events;private final RazorpayGateway gateway;
 BookingOperations(UserRepository u,ProductRepository p,BookingRepository b,PaymentRepository pay,WebhookEventRepository e,RazorpayGateway g){users=u;products=p;bookings=b;payments=pay;events=e;gateway=g;}
 record Checkout(UUID bookingId,String bookingReference,String razorpayOrderId,String razorpayKeyId,long amount,String currency,String productName){}
 @Transactional Checkout checkout(UUID userId,UUID productId,int quantity,LocalDate date,LocalDate endDate,Integer guestCount,String pickupLocation,String dropoffLocation,LocalTime serviceTime,String customerNotes,String contactPhone){
  if(quantity<1||quantity>12||date==null||date.isBefore(LocalDate.now()))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Select a valid future date and quantity (1–12).");
  AppUser user=users.findById(userId).orElseThrow(()->new ResponseStatusException(HttpStatus.UNAUTHORIZED));
  TravelProduct p=products.findLockedById(productId).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Product not found."));
  if(!p.active())throw new ResponseStatusException(HttpStatus.GONE,"This offer is no longer available.");
  if(!"INR".equals(p.currency()))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Only INR payments are currently enabled.");
  if((p.type()==ProductType.PARTNER_HOTEL||p.type()==ProductType.PARTNER_CAB)&&(contactPhone==null||!contactPhone.matches("[+]?[0-9]{10,15}")) )throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Enter a valid contact phone number for partner bookings.");
  if(p.type()==ProductType.PARTNER_HOTEL&&(endDate==null||!endDate.isAfter(date)||guestCount==null||guestCount<1))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Hotels require a check-out date after check-in and at least one guest.");
  if(p.type()==ProductType.PARTNER_CAB&&(pickupLocation==null||pickupLocation.isBlank()||dropoffLocation==null||dropoffLocation.isBlank()||serviceTime==null))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Cab bookings require pickup, drop-off and pickup time.");
  if(p.available()<quantity)throw new ResponseStatusException(HttpStatus.CONFLICT,"Not enough availability.");
  p.availableUnits-=quantity;
  BigDecimal total=p.price().multiply(BigDecimal.valueOf(quantity));
  String ref="II"+UUID.randomUUID().toString().replace("-","").substring(0,16).toUpperCase(Locale.ROOT);
  Booking b=bookings.save(new Booking(ref,user,p,quantity,date,endDate,guestCount,pickupLocation,dropoffLocation,serviceTime,customerNotes,contactPhone,total));
  RazorpayGateway.Order order=gateway.create(total,p.currency(),ref);
  payments.save(new PaymentRecord(b,order.id(),total,p.currency()));
  return new Checkout(b.id,ref,order.id(),gateway.keyId(),order.amount(),order.currency(),p.name());
 }
 @Transactional(readOnly=true) Checkout retry(UUID userId,String reference){
  Booking b=bookings.findByBookingReference(reference).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));
  if(!b.customer.id().equals(userId))throw new ResponseStatusException(HttpStatus.FORBIDDEN);
  if(b.status!=BookingStatus.PENDING_PAYMENT)throw new ResponseStatusException(HttpStatus.CONFLICT,"This booking is not awaiting payment.");
  PaymentRecord p=payments.findByBookingId(b.id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));
  return new Checkout(b.id,b.bookingReference,p.razorpayOrderId,gateway.keyId(),gateway.minorUnits(p.amount),p.currency,b.product.name);
 }
 @Transactional(readOnly=true) List<Map<String,Object>> mine(UUID userId){
  return bookings.findAllByCustomerIdOrderByCreatedAtDesc(userId).stream().map(b->Map.<String,Object>ofEntries(Map.entry("bookingReference",b.bookingReference),Map.entry("productName",b.product.name()),Map.entry("productType",b.product.type.name()),Map.entry("quantity",b.quantity),Map.entry("travelDate",b.travelDate),Map.entry("endDate",Objects.toString(b.endDate,"")),Map.entry("guestCount",Objects.toString(b.guestCount,"")),Map.entry("pickupLocation",Objects.toString(b.pickupLocation,"")),Map.entry("dropoffLocation",Objects.toString(b.dropoffLocation,"")),Map.entry("serviceTime",Objects.toString(b.serviceTime,"")),Map.entry("contactPhone",Objects.toString(b.contactPhone,"")),Map.entry("totalAmount",b.totalAmount),Map.entry("currency",b.currency),Map.entry("status",b.status.name()),Map.entry("fulfilmentStatus",b.fulfilmentStatus.name()))).toList();
 }
 @Transactional void verify(UUID userId,String order,String payment,String signature){
  PaymentRecord p=payments.findByRazorpayOrderId(order).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Payment order not found."));
  Booking b=p.booking;if(!b.customer.id().equals(userId))throw new ResponseStatusException(HttpStatus.FORBIDDEN);
  if(!gateway.checkoutValid(order,payment,signature))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Payment signature verification failed.");
  if(!gateway.paymentCapturedForOrder(payment,order,p.amount))throw new ResponseStatusException(HttpStatus.CONFLICT,"Payment is not captured yet. Your booking will update after payment confirmation.");
  p.captured(payment);b.status=BookingStatus.CONFIRMED;
 }
 @Transactional void webhook(String eventId,String order,String payment,String event){
  PaymentRecord p=payments.findByRazorpayOrderId(order).orElse(null);if(p==null)return;
  if(eventId!=null&&events.existsById(eventId))return;
  if("payment.captured".equals(event)){
   if(!gateway.paymentCapturedForOrder(payment,order,p.amount))throw new ResponseStatusException(HttpStatus.CONFLICT,"Captured payment details do not match the booking.");
   p.captured(payment);p.booking.status=BookingStatus.CONFIRMED;
  }
  else if("payment.failed".equals(event)){p.failed(); /* A failed attempt does not release stock: the customer may retry this Razorpay order. */ }
  if(eventId!=null)events.save(new ProcessedWebhookEvent(eventId));
 }
}
@RestController @RequestMapping("/api/bookings")
class BookingApi {
 private final BookingOperations ops;BookingApi(BookingOperations o){ops=o;}
 record CheckoutRequest(@NotNull UUID productId,@Min(1) @Max(12) int quantity,@NotNull LocalDate travelDate,LocalDate endDate,@Min(1) @Max(20) Integer guestCount,@Size(max=240) String pickupLocation,@Size(max=240) String dropoffLocation,LocalTime serviceTime,@Size(max=500) String customerNotes,@Pattern(regexp="[+]?[0-9]{10,15}") String contactPhone){}
 record VerifyRequest(@NotBlank String razorpayOrderId,@NotBlank String razorpayPaymentId,@NotBlank String razorpaySignature){}
 @PostMapping("/checkout") BookingOperations.Checkout checkout(@AuthenticationPrincipal String id,@Valid @RequestBody CheckoutRequest r){return ops.checkout(UUID.fromString(id),r.productId(),r.quantity(),r.travelDate(),r.endDate(),r.guestCount(),r.pickupLocation(),r.dropoffLocation(),r.serviceTime(),r.customerNotes(),r.contactPhone());}
 @PostMapping("/{reference}/retry-payment") BookingOperations.Checkout retry(@AuthenticationPrincipal String id,@PathVariable String reference){return ops.retry(UUID.fromString(id),reference);}
 @PostMapping("/verify-payment") void verify(@AuthenticationPrincipal String id,@Valid @RequestBody VerifyRequest r){ops.verify(UUID.fromString(id),r.razorpayOrderId(),r.razorpayPaymentId(),r.razorpaySignature());}
 @GetMapping("/mine") List<Map<String,Object>> mine(@AuthenticationPrincipal String id){return ops.mine(UUID.fromString(id));}
}
@RestController @RequestMapping("/api/payments/razorpay")
class RazorpayWebhookApi {
 private final RazorpayGateway gateway;private final BookingOperations ops;private final ObjectMapper mapper;
 RazorpayWebhookApi(RazorpayGateway g,BookingOperations o,ObjectMapper m){gateway=g;ops=o;mapper=m;}
 @PostMapping("/webhook") ResponseEntity<Void> webhook(@RequestBody String raw,@RequestHeader(value="X-Razorpay-Signature",required=false) String signature,@RequestHeader(value="x-razorpay-event-id",required=false) String eventId){
  if(!gateway.webhookValid(raw,signature))return ResponseEntity.status(401).build();
  try{JsonNode root=mapper.readTree(raw);String event=root.path("event").asText();JsonNode entity=root.path("payload").path("payment").path("entity");
   String order=entity.path("order_id").asText("");String payment=entity.path("id").asText("");
   if(!order.isBlank())ops.webhook(eventId,order,payment,event);
   return ResponseEntity.ok().build();
  }catch(Exception e){return ResponseEntity.badRequest().build();}
 }
}
@RestController @RequestMapping("/api/admin/products") @PreAuthorize("hasRole('ADMIN')")
class AdminProductsApi {
 private final ProductRepository products;AdminProductsApi(ProductRepository p){products=p;}
 record ProductRequest(@NotBlank @Size(max=180) String name,@NotBlank @Size(max=4000) String description,@NotNull ProductType type,@Size(max=180) String supplierName,@NotNull @DecimalMin("1.00") BigDecimal unitPrice,@Pattern(regexp="INR") String currency,@Min(0) int availableUnits){}
 @GetMapping List<TravelProduct> all(){return products.findAll();}
 @PostMapping TravelProduct create(@Valid @RequestBody ProductRequest r){if(r.type()!=ProductType.OWN_PACKAGE&&(r.supplierName()==null||r.supplierName().isBlank()))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Supplier name is required for partner inventory.");TravelProduct p=new TravelProduct();p.name=r.name();p.description=r.description();p.type=r.type();p.supplierName=r.supplierName();p.unitPrice=r.unitPrice();p.currency=r.currency()==null?"INR":r.currency();p.availableUnits=r.availableUnits();return products.save(p);}
 @PatchMapping("/{id}/availability") TravelProduct stock(@PathVariable UUID id,@RequestParam @Min(0) int units){TravelProduct p=products.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));p.availableUnits=units;return products.save(p);}
 @PatchMapping("/{id}/active") TravelProduct active(@PathVariable UUID id,@RequestParam boolean active){TravelProduct p=products.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));p.active=active;return products.save(p);}
}

@RestController @RequestMapping("/api/admin/bookings") @PreAuthorize("hasRole('ADMIN')")
class AdminBookingsApi {
 private final BookingRepository bookings;AdminBookingsApi(BookingRepository b){bookings=b;}
 @GetMapping @Transactional(readOnly=true) List<Map<String,Object>> all(){
  return bookings.findAll().stream().map(b->Map.<String,Object>ofEntries(Map.entry("bookingReference",b.bookingReference),Map.entry("customerName",b.customer.fullName),Map.entry("customerEmail",b.customer.email),Map.entry("productName",b.product.name),Map.entry("productType",b.product.type.name()),Map.entry("travelDate",b.travelDate),Map.entry("endDate",Objects.toString(b.endDate,"")),Map.entry("guestCount",Objects.toString(b.guestCount,"")),Map.entry("pickupLocation",Objects.toString(b.pickupLocation,"")),Map.entry("dropoffLocation",Objects.toString(b.dropoffLocation,"")),Map.entry("serviceTime",Objects.toString(b.serviceTime,"")),Map.entry("contactPhone",Objects.toString(b.contactPhone,"")),Map.entry("quantity",b.quantity),Map.entry("totalAmount",b.totalAmount),Map.entry("currency",b.currency),Map.entry("status",b.status.name()),Map.entry("fulfilmentStatus",b.fulfilmentStatus.name()))).toList();
 }
 @Transactional
 @PatchMapping("/{reference}/partner-confirmation")
 Map<String,String> partnerConfirmation(@PathVariable String reference,@RequestParam boolean confirmed){
  Booking b=bookings.findByBookingReference(reference).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));
  if(b.status!=BookingStatus.CONFIRMED)throw new ResponseStatusException(HttpStatus.CONFLICT,"Only paid bookings can be sent for partner confirmation.");
  if(b.product.type==ProductType.OWN_PACKAGE)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"This booking is operated directly.");
  b.fulfilmentStatus=confirmed?FulfilmentStatus.PARTNER_CONFIRMED:FulfilmentStatus.PARTNER_CONFIRMATION_REQUIRED;
  bookings.save(b);return Map.of("bookingReference",reference,"fulfilmentStatus",b.fulfilmentStatus.name());
 }
}
