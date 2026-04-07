package com.hotel.luxuryhotel.service;

import com.hotel.luxuryhotel.entity.Booking;
import com.hotel.luxuryhotel.entity.Payment;
import com.hotel.luxuryhotel.repository.BookingRepository;
import com.hotel.luxuryhotel.repository.PaymentRepository;

import org.springframework.stereotype.Service;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final BookingRepository bookingRepository;

    public PaymentService(PaymentRepository paymentRepository,
                          BookingRepository bookingRepository) {
        this.paymentRepository = paymentRepository;
        this.bookingRepository = bookingRepository;
    }

    // 💳 Make Payment
    public Payment makePayment(Integer bookingId, String method) {

        // 1️⃣ Get booking
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found"));

        // 2️⃣ Check already paid
        if (booking.getStatus().equals("CONFIRMED")) {
            throw new RuntimeException("Booking already paid");
        }

        // 3️⃣ Create Payment
        Payment payment = new Payment();
        payment.setAmount(booking.getTotalAmount());
        payment.setPaymentMethod(method);
        payment.setPaymentStatus("SUCCESS"); // simulated success
        payment.setBooking(booking);

        // 4️⃣ Update booking status
        booking.setStatus("CONFIRMED");

        bookingRepository.save(booking);

        return paymentRepository.save(payment);
    }

    // 📌 Get payment by booking
    public Payment getPaymentByBooking(Integer bookingId) {
        return paymentRepository.findByBookingBookingId(bookingId)
                .orElseThrow(() -> new RuntimeException("Payment not found"));
    }
}