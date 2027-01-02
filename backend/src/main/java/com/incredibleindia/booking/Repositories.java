package com.incredibleindia.booking;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
interface UserRepository extends JpaRepository<AppUser,UUID>{Optional<AppUser> findByEmail(String email);boolean existsByEmail(String email);}
interface ProductRepository extends JpaRepository<TravelProduct,UUID>{List<TravelProduct> findAllByActiveTrueOrderByNameAsc();}
interface BookingRepository extends JpaRepository<Booking,UUID>{List<Booking> findAllByCustomerIdOrderByCreatedAtDesc(UUID id);}
interface PaymentRepository extends JpaRepository<PaymentRecord,UUID>{Optional<PaymentRecord> findByRazorpayOrderId(String id);}
