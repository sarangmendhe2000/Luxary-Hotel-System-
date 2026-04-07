package com.hotel.luxuryhotel.service;

import com.hotel.luxuryhotel.dto.RecommendationRequest;
import com.hotel.luxuryhotel.dto.RecommendationResponse;
import com.hotel.luxuryhotel.entity.Room;
import com.hotel.luxuryhotel.repository.RoomRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RecommendationService {

    private final RoomRepository roomRepository;

    public List<RecommendationResponse> recommendRooms(RecommendationRequest request) {

        List<Room> rooms = roomRepository.findAll();

        // Step 1: Filter within budget
        List<Room> filtered = rooms.stream()
                .filter(room -> room.getPrice() != null && room.getPrice() <= request.getBudget())
                .filter(room -> Boolean.TRUE.equals(room.getAvailable()))
                .filter(room -> request.getRoomType() == null ||
                        (room.getRoomType() != null &&
                                room.getRoomType().equalsIgnoreCase(request.getRoomType())))
                .toList();

        // Step 2: If empty → fallback
        if (filtered.isEmpty()) {
            filtered = rooms.stream()
                    .filter(room -> Boolean.TRUE.equals(room.getAvailable()))
                    .sorted((a, b) -> Double.compare(a.getPrice(), b.getPrice())) // cheapest first
                    .limit(1) // return 1 best fallback
                    .toList();
        }

        // Step 3: Convert to response
        return filtered.stream()
                .map(room -> new RecommendationResponse(
                        room.getRoomId(),
                        room.getRoomType(),
                        room.getPrice(),
                        "Recommended based on your budget"
                ))
                .toList();
    }

    // 🔥 Helper class for scoring
    private static class RecommendationWrapper {
        private final Room room;
        private final int score;

        public RecommendationWrapper(Room room, int score) {
            this.room = room;
            this.score = score;
        }

        public Room getRoom() {
            return room;
        }

        public int getScore() {
            return score;
        }
    }
}