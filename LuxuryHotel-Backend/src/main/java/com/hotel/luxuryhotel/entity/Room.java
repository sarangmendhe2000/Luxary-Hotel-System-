package com.hotel.luxuryhotel.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "Rooms")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor

public class Room {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer roomId;

    @Column(name = "room_type")
    private String roomType;

    private Double price;

    private Boolean available;

    // Many Rooms → One Hotel
    @ManyToOne
    @JoinColumn(name = "hotelId")
    private Hotel hotel;
}
