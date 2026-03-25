package com.hotel.luxuryhotel.controller;

import com.hotel.luxuryhotel.entity.Booking;
import com.hotel.luxuryhotel.entity.User;
import com.hotel.luxuryhotel.service.BookingService;
import com.hotel.luxuryhotel.repository.UserRepository;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private final BookingService bookingService;
    private final UserRepository userRepository;

    public BookingController(BookingService bookingService,
                             UserRepository userRepository) {
        this.bookingService = bookingService;
        this.userRepository = userRepository;
    }

    //  Book Room (NO userId)
    @PostMapping("/book")
    public Booking bookRoom(@RequestParam Integer roomId,
                            @RequestParam String checkIn,
                            @RequestParam String checkOut) {

        //  Get logged-in user email from JWT
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();

        //  Fetch user from DB
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return bookingService.bookRoom(
                user.getUserId(),
                roomId,
                LocalDate.parse(checkIn),
                LocalDate.parse(checkOut)
        );
    }

    //  Get My Bookings
    @GetMapping("/my")
    public List<Booking> getMyBookings() {

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return bookingService.getUserBookings(user.getUserId());
    }

    @PutMapping("/cancel/{id}")
    public Booking cancelBooking(@PathVariable Integer id) {
        return bookingService.cancelBooking(id);
    }

    @GetMapping("/all")
    public List<Booking> getAllBookings() {
        return bookingService.getAllBookings();
    }
}