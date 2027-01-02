package com.incredibleindia.booking;
import jakarta.persistence.*;import java.time.Instant;
@Entity @Table(name="processed_webhook_events")
public class ProcessedWebhookEvent {
 @Id @Column(length=120) String eventId;
 @Column(nullable=false) Instant processedAt=Instant.now();
 protected ProcessedWebhookEvent(){}
 ProcessedWebhookEvent(String id){eventId=id;}
}