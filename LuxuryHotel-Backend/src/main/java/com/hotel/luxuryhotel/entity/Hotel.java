package com.hotel.luxuryhotel.entity;

import jakarta.persistence.*;
import lombok.*;
import java.util.List;

@Entity
@Table(name = "Hotels")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor



public class Hotel {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer hotelId;

    private String name;

    private String location;

    private String description;

    private Double rating;

    // One Hotel → Many Rooms
    @OneToMany(mappedBy = "hotel", cascade = CascadeType.ALL)
    private List<Room> rooms;

    // Many Hotels ↔ Many Amenities
    @ManyToMany
    @JoinTable(
            name = "hotel_amenities",
            joinColumns = @JoinColumn(name = "hotelId"),
            inverseJoinColumns = @JoinColumn(name = "AmenityId")
    )
    private List<Amenities> amenities;
}
