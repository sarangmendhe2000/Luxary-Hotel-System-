package com.hotel.luxuryhotel.service;

import com.hotel.luxuryhotel.entity.Booking;
import com.hotel.luxuryhotel.entity.Room;
import com.hotel.luxuryhotel.entity.User;
import com.hotel.luxuryhotel.repository.BookingRepository;
import com.hotel.luxuryhotel.repository.RoomRepository;
import com.hotel.luxuryhotel.repository.UserRepository;

import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final RoomRepository roomRepository;
    private final UserRepository userRepository;

    public BookingService(BookingRepository bookingRepository,
                          RoomRepository roomRepository,
                          UserRepository userRepository) {
        this.bookingRepository = bookingRepository;
        this.roomRepository = roomRepository;
        this.userRepository = userRepository;
    }

    // 🔥 MAIN METHOD: Book Room
    public Booking bookRoom(Integer userId, Integer roomId,
                            LocalDate checkIn, LocalDate checkOut) {

        // 1️⃣ Validate Dates
        if (checkIn.isAfter(checkOut) || checkIn.isEqual(checkOut)) {
            throw new RuntimeException("Invalid booking dates");
        }

        // 2️⃣ Get User & Room
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new RuntimeException("Room not found"));

        // 3️⃣ Check Availability 🔥
        List<Booking> conflicts = bookingRepository
                .findByRoomAndCheckOutDateAfterAndCheckInDateBefore(
                        room, checkIn, checkOut);

        if (!conflicts.isEmpty()) {
            throw new RuntimeException("Room already booked for selected dates");
        }

        // 4️⃣ Calculate Price
        long days = ChronoUnit.DAYS.between(checkIn, checkOut);
        double totalPrice = days * room.getPrice();

        // 5️⃣ Create Booking
        Booking booking = new Booking();
        booking.setUser(user);
        booking.setRoom(room);
        booking.setCheckInDate(checkIn);
        booking.setCheckOutDate(checkOut);
        booking.setTotalAmount(totalPrice);
        booking.setStatus("PENDING_PAYMENT");

        // 6️⃣ Save
        return bookingRepository.save(booking);
    }

    // 📌 Get bookings of logged-in user
    public List<Booking> getUserBookings(Integer userId) {
        return bookingRepository.findByUserUserId(userId);
    }

    // ❌ Cancel booking
    public Booking cancelBooking(Integer bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found"));

        booking.setStatus("CANCELLED");
        return bookingRepository.save(booking);
    }

    //get All booking
    public List<Booking> getAllBookings() {
        return bookingRepository.findAll();
    }
}