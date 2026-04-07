package com.hotel.luxuryhotel.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "payments")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long paymentId;

    private Double amount;

    private String paymentStatus;

    private String paymentMethod;

    // One Payment → One Booking
    @OneToOne
    @JoinColumn(name = "BookingId")
    private Booking booking;
}