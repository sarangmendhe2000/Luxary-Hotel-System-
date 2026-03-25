package com.hotel.luxuryhotel.controller;

import com.hotel.luxuryhotel.entity.Payment;
import com.hotel.luxuryhotel.service.PaymentService;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    // 💳 Make Payment
    @PostMapping("/pay")
    public Payment pay(@RequestParam Integer bookingId,
                       @RequestParam String method) {

        return paymentService.makePayment(bookingId, method);
    }

    // 📌 Get Payment Details
    @GetMapping("/{bookingId}")
    public Payment getPayment(@PathVariable Integer bookingId) {
        return paymentService.getPaymentByBooking(bookingId);
    }
}