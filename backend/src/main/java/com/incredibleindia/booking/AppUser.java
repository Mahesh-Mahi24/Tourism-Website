package com.incredibleindia.booking;
import jakarta.persistence.*;import java.time.Instant;import java.util.UUID;
@Entity @Table(name="app_users")
public class AppUser {
 @Id @GeneratedValue(strategy=GenerationType.UUID) UUID id;
 @Column(nullable=false,length=120) String fullName;
 @Column(nullable=false,unique=true,length=254) String email;
 @Column(nullable=false,length=100) String passwordHash;
 @Enumerated(EnumType.STRING) @Column(nullable=false,length=20) UserRole role=UserRole.CUSTOMER;
 @Column(nullable=false) boolean enabled=true;
 @Column(nullable=false) Instant createdAt=Instant.now();
 protected AppUser(){}
 AppUser(String n,String e,String p){fullName=n;email=e;passwordHash=p;}
 UUID id(){return id;} String name(){return fullName;} String email(){return email;} String hash(){return passwordHash;} UserRole role(){return role;} boolean enabled(){return enabled;}
}