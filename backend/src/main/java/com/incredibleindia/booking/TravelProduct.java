package com.incredibleindia.booking;
import jakarta.persistence.*;import java.math.BigDecimal;import java.time.Instant;import java.util.UUID;
@Entity @Table(name="travel_products")
public class TravelProduct {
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
 UUID id(){return id;} String name(){return name;} String description(){return description;} ProductType type(){return type;} String supplierName(){return supplierName;} BigDecimal price(){return unitPrice;} String currency(){return currency;} int available(){return availableUnits;} boolean active(){return active;}
}