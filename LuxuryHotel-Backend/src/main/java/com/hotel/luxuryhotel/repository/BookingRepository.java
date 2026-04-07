package com.hotel.luxuryhotel.repository;

import com.hotel.luxuryhotel.entity.Booking;
import com.hotel.luxuryhotel.entity.Room;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Integer> {

    // Get bookings of a user
    List<Booking> findByUserUserId(Integer userId);

    // Check room availability (IMPORTANT)
    List<Booking> findByRoomAndCheckOutDateAfterAndCheckInDateBefore(
            Room room,
            LocalDate checkInDate,
            LocalDate checkOutDate
    );
}