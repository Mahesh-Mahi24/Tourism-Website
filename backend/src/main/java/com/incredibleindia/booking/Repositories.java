package com.incredibleindia.booking;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
interface UserRepository extends JpaRepository<AppUser,UUID>{Optional<AppUser> findByEmail(String email);boolean existsByEmail(String email);}
interface ProductRepository extends JpaRepository<TravelProduct,UUID>{
 List<TravelProduct> findAllByActiveTrueOrderByNameAsc();
 @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
 @org.springframework.data.jpa.repository.Query("select p from TravelProduct p where p.id = :id")
 Optional<TravelProduct> findLockedById(@org.springframework.data.repository.query.Param("id") UUID id);
}
interface BookingRepository extends JpaRepository<Booking,UUID>{List<Booking> findAllByCustomerIdOrderByCreatedAtDesc(UUID id);Optional<Booking> findByBookingReference(String ref);}
interface PaymentRepository extends JpaRepository<PaymentRecord,UUID>{Optional<PaymentRecord> findByRazorpayOrderId(String id);Optional<PaymentRecord> findByBookingId(UUID id);}
interface WebhookEventRepository extends JpaRepository<ProcessedWebhookEvent,String>{}
