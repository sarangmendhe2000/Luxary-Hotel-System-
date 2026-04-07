package com.hotel.luxuryhotel.chatbot;

import com.hotel.luxuryhotel.entity.Room;
import com.hotel.luxuryhotel.service.BookingService;
import com.hotel.luxuryhotel.service.RoomService;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import com.hotel.luxuryhotel.service.RecommendationService;
import com.hotel.luxuryhotel.dto.RecommendationRequest;

@Service
public class ChatService {

    private final RoomService roomService;
    private final BookingService bookingService;
    private final RecommendationService recommendationService;

    private Map<String, ChatSession> sessions = new HashMap<>();

    public ChatService(RoomService roomService,
                       BookingService bookingService,
                       RecommendationService recommendationService) {
        this.roomService = roomService;
        this.bookingService = bookingService;
        this.recommendationService = recommendationService;
    }

    // 🔥 MANUAL INTENT DETECTION (NO AI)
    private Intent detectIntent(String message) {

        message = message.toLowerCase();

        if (message.contains("recommend") ||
                message.contains("suggest") ||
                message.contains("under") ||
                message.contains("budget") ||
                message.contains("cheap") ||
                message.contains("best")) {
            return Intent.RECOMMEND_ROOM;
        }

        if (message.contains("hello") || message.contains("hi")) {
            return Intent.GREETING;
        }

        if (message.contains("book")) {
            return Intent.BOOK_ROOM;
        }

        if (message.contains("cancel")) {
            return Intent.CANCEL_BOOKING;
        }

        if (message.contains("room")) {
            return Intent.SEARCH_ROOMS;
        }

        return Intent.UNKNOWN;
    }

    // 💬 MAIN CHAT METHOD
    public ChatResponse chat(String message) {

        String userId = SecurityContextHolder.getContext()
                .getAuthentication()
                .getName();

        ChatSession session = sessions.getOrDefault(userId, new ChatSession());

        // 🔥 MULTI-STEP FLOW
        if (session.getStep() != null) {

            switch (session.getStep()) {

                case "CHECK_IN":
                    try {
                        LocalDate.parse(message);
                        session.setCheckInDate(message);
                    } catch (Exception e) {
                        return new ChatResponse("❌ Invalid date format (YYYY-MM-DD)");
                    }

                    session.setStep("CHECK_OUT");
                    sessions.put(userId, session);
                    return new ChatResponse("Enter check-out date (YYYY-MM-DD)");

                case "CHECK_OUT":
                    try {
                        LocalDate.parse(message);
                        session.setCheckOutDate(message);
                    } catch (Exception e) {
                        return new ChatResponse("❌ Invalid date format (YYYY-MM-DD)");
                    }

                    session.setStep("ROOM_ID");
                    sessions.put(userId, session);
                    return new ChatResponse("Enter room ID");

                case "ROOM_ID":
                    try {
                        session.setRoomId(Integer.parseInt(message));
                    } catch (Exception e) {
                        return new ChatResponse("❌ Invalid room ID");
                    }

                    Optional<Room> optionalRoom = roomService.getRoomById(session.getRoomId());

                    if (optionalRoom.isEmpty()) {
                        return new ChatResponse("❌ Room not found");
                    }

                    Room room = optionalRoom.get();

                    if (!Boolean.TRUE.equals(room.getAvailable())) {
                        return new ChatResponse("❌ Room is not available");
                    }

                    try {
                        bookingService.bookRoom(
                                1, // TEMP userId
                                session.getRoomId(),
                                LocalDate.parse(session.getCheckInDate()),
                                LocalDate.parse(session.getCheckOutDate())
                        );
                    } catch (Exception e) {
                        return new ChatResponse("❌ Booking failed");
                    }

                    sessions.remove(userId);
                    return new ChatResponse("✅ Booking Confirmed!");
            }
        }

        // 🔥 MANUAL INTENT
        Intent intent = detectIntent(message);

        switch (intent) {

            case GREETING:
                return new ChatResponse("Welcome to Luxury Hotel! 😊 How can I help you?");

            case BOOK_ROOM:
                session.setStep("CHECK_IN");
                sessions.put(userId, session);
                return new ChatResponse("Enter check-in date (YYYY-MM-DD)");

            case SEARCH_ROOMS:

                var rooms = roomService.getAllRooms();

                if (rooms.isEmpty()) {
                    return new ChatResponse("No rooms available");
                }

                StringBuilder sb = new StringBuilder("Available Rooms:\n");

                for (Room r : rooms) {
                    sb.append("Room ID: ").append(r.getRoomId())
                            .append(", Type: ").append(r.getRoomType())
                            .append(", Price: ").append(r.getPrice())
                            .append("\n");
                }

                return new ChatResponse(sb.toString());

            case RECOMMEND_ROOM:

                int budget = 2000; // default
                String roomType = null;

                try {
                    String[] words = message.toLowerCase().split(" ");

                    for (String word : words) {

                        // 🎯 Extract budget
                        String cleaned = word.replaceAll("[^0-9]", "");
                        if (cleaned.matches("\\d+")) {
                            budget = Integer.parseInt(cleaned);
                        }

                        // 🎯 Extract room type
                        if (word.contains("deluxe")) {
                            roomType = "DELUXE";
                        } else if (word.contains("suite")) {
                            roomType = "SUITE";
                        } else if (word.contains("standard")) {
                            roomType = "STANDARD";
                        }
                    }

                } catch (Exception e) {
                    return new ChatResponse("Please provide valid input 😊");
                }

                RecommendationRequest request = new RecommendationRequest();
                request.setBudget(budget);
                request.setRoomType(roomType); // ✅ NEW

                var recommendations = recommendationService.recommendRooms(request);

                if (recommendations.isEmpty()) {
                    return new ChatResponse("No rooms found 😔 Try increasing budget.");
                }

                StringBuilder res = new StringBuilder("🏨 Recommended Rooms:\n");

                for (var r : recommendations) {
                    res.append("✨ ")
                            .append(r.getRoomType())
                            .append(" Room - ₹")
                            .append(r.getPrice())
                            .append("\n");
                }

                return new ChatResponse(res.toString());
            case CANCEL_BOOKING:
                return new ChatResponse("Please provide booking ID to cancel.");

            default:
                return new ChatResponse("I can help you with booking rooms, searching rooms, or cancelling bookings 😊");
        }
    }
}