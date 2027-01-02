package com.incredibleindia.booking;
import jakarta.persistence.*;import java.math.BigDecimal;import java.time.Instant;import java.util.UUID;
@Entity @Table(name="payment_records")
public class PaymentRecord {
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
 void failed(){status="ATTEMPT_FAILED";}
}