package com.incredibleindia.booking;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

enum UserRole { CUSTOMER, ADMIN }
enum ProductType { OWN_PACKAGE, PARTNER_HOTEL, PARTNER_CAB, PARTNER_EXPERIENCE }
enum BookingStatus { PENDING_PAYMENT, CONFIRMED, PAYMENT_FAILED, CANCELLED, REFUND_PENDING, REFUNDED }
enum FulfilmentStatus { NOT_STARTED, OWN_OPERATIONS, PARTNER_CONFIRMATION_REQUIRED, PARTNER_CONFIRMED, FULFILLED }

@Entity @Table(name="app_users")
class AppUser {
 @Id @GeneratedValue(strategy=GenerationType.UUID) UUID id;
 @Column(nullable=false,length=120) String fullName;
 @Column(nullable=false,unique=true,length=254) String email;
 @Column(nullable=false,length=100) String passwordHash;
 @Enumerated(EnumType.STRING) @Column(nullable=false,length=20) UserRole role=UserRole.CUSTOMER;
 @Column(nullable=false) boolean enabled=true;
 @Column(nullable=false) Instant createdAt=Instant.now();
 protected AppUser(){}
 AppUser(String n,String e,String p){fullName=n;email=e;passwordHash=p;}
 UUID id(){return id;} String name(){return fullName;} String email(){return email;} String hash(){return passwordHash;}
 UserRole role(){return role;} boolean enabled(){return enabled;}
}
@Entity @Table(name="travel_products")
class TravelProduct {
 @Id @GeneratedValue(strategy=GenerationType.UUID) UUID id;
 @Column(nullable=false,length=180) String name;
 @Column(nullable=false,length=4000) String description;
 @Enumerated(EnumType.STRING) @Column(nullable=false,length=32) ProductType type;
 @Column(length=180) String supplierName;
 @Column(nullable=false,precision=12,scale=2) BigDecimal unitPrice;
 @Column(nullable=false,length=3) String currency="INR";
 @Column(nullable=false) int availableUnits;
 @Column(nullable=false) boolean active=true;
 @Version long version;
 @Column(nullable=false) Instant createdAt=Instant.now();
 protected TravelProduct(){}
 UUID id(){return id;} String name(){return name;} String description(){return description;} ProductType type(){return type;}
 String supplierName(){return supplierName;} BigDecimal price(){return unitPrice;} String currency(){return currency;}
 int available(){return availableUnits;} boolean active(){return active;}
}
@Entity @Table(name="bookings")
class Booking {
 @Id @GeneratedValue(strategy=GenerationType.UUID) UUID id;
 @Column(nullable=false,unique=true,length=24) String bookingReference;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="customer_id") AppUser customer;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="product_id") TravelProduct product;
 @Column(nullable=false) int quantity;
 @Column(nullable=false) LocalDate travelDate;
 @Column(nullable=false,precision=12,scale=2) BigDecimal totalAmount;
 @Column(nullable=false,length=3) String currency;
 @Enumerated(EnumType.STRING) @Column(nullable=false,length=24) BookingStatus status=BookingStatus.PENDING_PAYMENT;
 @Enumerated(EnumType.STRING) @Column(nullable=false,length=40) FulfilmentStatus fulfilmentStatus;
 @Column(nullable=false) Instant createdAt=Instant.now();
 @Version long version;
 protected Booking(){}
 Booking(String ref,AppUser u,TravelProduct p,int q,LocalDate d,BigDecimal total){
  bookingReference=ref;customer=u;product=p;quantity=q;travelDate=d;totalAmount=total;currency=p.currency;
  fulfilmentStatus=p.type==ProductType.OWN_PACKAGE?FulfilmentStatus.OWN_OPERATIONS:FulfilmentStatus.PARTNER_CONFIRMATION_REQUIRED;
 }
}
@Entity @Table(name="payment_records")
class PaymentRecord {
 @Id @GeneratedValue(strategy=GenerationType.UUID) UUID id;
 @OneToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="booking_id",unique=true) Booking booking;
 @Column(nullable=false,unique=true,length=80) String razorpayOrderId;
 @Column(unique=true,length=80) String razorpayPaymentId;
 @Column(nullable=false,precision=12,scale=2) BigDecimal amount;
 @Column(nullable=false,length=3) String currency;
 @Column(nullable=false,length=24) String status="ORDER_CREATED";
 @Column(length=120) String lastWebhookEventId;
 @Column(nullable=false) Instant createdAt=Instant.now();
 protected PaymentRecord(){}
 PaymentRecord(Booking b,String order,BigDecimal a,String c){booking=b;razorpayOrderId=order;amount=a;currency=c;}
 void captured(String id){razorpayPaymentId=id;status="CAPTURED";}
 void failed(){status="FAILED";}
}