package com.hotel.luxuryhotel.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

@Entity
@Table(name = "Bookings")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer bookingId;

    private LocalDate checkInDate;

    private LocalDate checkOutDate;

    private Double totalAmount;

    private String status;

    // Many Bookings → One User
    @ManyToOne
    @JoinColumn(name = "UserId")
    private User user;

    // Many Bookings → One Room
    @ManyToOne
    @JoinColumn(name = "RoomId")
    private Room room;
}