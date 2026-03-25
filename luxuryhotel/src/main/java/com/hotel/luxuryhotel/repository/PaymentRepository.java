package com.hotel.luxuryhotel.repository;

import com.hotel.luxuryhotel.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    Optional<Payment> findByBookingBookingId(Integer bookingId);
}