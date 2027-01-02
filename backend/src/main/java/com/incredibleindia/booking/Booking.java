package com.incredibleindia.booking;
import jakarta.persistence.*;import java.math.BigDecimal;import java.time.Instant;import java.time.LocalDate;import java.time.LocalTime;import java.util.UUID;
@Entity @Table(name="bookings")
public class Booking {
 @Id @GeneratedValue(strategy=GenerationType.UUID) UUID id;
 @Column(nullable=false,unique=true,length=24) String bookingReference;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="customer_id") AppUser customer;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="product_id") TravelProduct product;
 @Column(nullable=false) int quantity;
 @Column(nullable=false) LocalDate travelDate;
 LocalDate endDate;
 Integer guestCount;
 @Column(length=240) String pickupLocation;
 @Column(length=240) String dropoffLocation;
 LocalTime serviceTime;
 @Column(length=500) String customerNotes;\n @Column(length=24) String contactPhone;
 @Column(nullable=false,precision=12,scale=2) BigDecimal totalAmount;
 @Column(nullable=false,length=3) String currency;
 @Enumerated(EnumType.STRING) @Column(nullable=false,length=24) BookingStatus status=BookingStatus.PENDING_PAYMENT;
 @Enumerated(EnumType.STRING) @Column(nullable=false,length=40) FulfilmentStatus fulfilmentStatus;
 @Column(nullable=false) Instant createdAt=Instant.now();
 @Version long version;
 protected Booking(){}
 Booking(String ref,AppUser u,TravelProduct p,int q,LocalDate d,LocalDate end,Integer guests,String pickup,String dropoff,LocalTime time,String notes,String phone,BigDecimal total){bookingReference=ref;customer=u;product=p;quantity=q;travelDate=d;endDate=end;guestCount=guests;pickupLocation=pickup;dropoffLocation=dropoff;serviceTime=time;customerNotes=notes;contactPhone=phone;totalAmount=total;currency=p.currency;fulfilmentStatus=p.type==ProductType.OWN_PACKAGE?FulfilmentStatus.OWN_OPERATIONS:FulfilmentStatus.PARTNER_CONFIRMATION_REQUIRED;}
}