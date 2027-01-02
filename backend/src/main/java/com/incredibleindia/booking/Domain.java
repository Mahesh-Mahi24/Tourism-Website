package com.incredibleindia.booking;
enum UserRole { CUSTOMER, ADMIN }
enum ProductType { OWN_PACKAGE, PARTNER_HOTEL, PARTNER_CAB, PARTNER_EXPERIENCE }
enum BookingStatus { PENDING_PAYMENT, CONFIRMED, PAYMENT_FAILED, CANCELLED, REFUND_PENDING, REFUNDED }
enum FulfilmentStatus { NOT_STARTED, OWN_OPERATIONS, PARTNER_CONFIRMATION_REQUIRED, PARTNER_CONFIRMED, FULFILLED }

@Entity @Table(name="processed_webhook_events")
class ProcessedWebhookEvent {
 @Id @Column(length=120) String eventId;
 @Column(nullable=false) Instant processedAt=Instant.now();
 protected ProcessedWebhookEvent(){}
 ProcessedWebhookEvent(String id){eventId=id;}
}
