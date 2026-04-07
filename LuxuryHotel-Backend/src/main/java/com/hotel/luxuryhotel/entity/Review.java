package com.hotel.luxuryhotel.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "reviews")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Review {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long reviewId;

    private Integer rating;

    private String comment;

    // Many Reviews → One User
    @ManyToOne
    @JoinColumn(name = "UserId")
    private User user;

    // Many Reviews → One Hotel
    @ManyToOne
    @JoinColumn(name = "HotelId")
    private Hotel hotel;
}