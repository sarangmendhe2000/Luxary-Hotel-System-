package com.hotel.luxuryhotel.entity;

import jakarta.persistence.*;
import lombok.*;
import java.util.List;

@Entity
@Table(name = "amenities")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Amenities {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer amenityId;

    private String name;

    // Many Amenities ↔ Many Hotels
    @ManyToMany(mappedBy = "amenities")
    private List<Hotel> hotels;
}