package com.incredibleindia.booking;
import jakarta.persistence.*;import java.math.BigDecimal;import java.time.Instant;import java.time.LocalDate;import java.util.UUID;
@Entity @Table(name="bookings")
public class Booking {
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
 Booking(String ref,AppUser u,TravelProduct p,int q,LocalDate d,BigDecimal total){bookingReference=ref;customer=u;product=p;quantity=q;travelDate=d;totalAmount=total;currency=p.currency;fulfilmentStatus=p.type==ProductType.OWN_PACKAGE?FulfilmentStatus.OWN_OPERATIONS:FulfilmentStatus.PARTNER_CONFIRMATION_REQUIRED;}
}