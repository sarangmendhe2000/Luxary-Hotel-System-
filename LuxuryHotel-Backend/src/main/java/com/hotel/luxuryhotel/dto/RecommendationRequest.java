package com.hotel.luxuryhotel.dto;

import lombok.Data;

@Data
public class RecommendationRequest {
    private double budget;
    private String roomType; // OPTIONAL (DELUXE, SUITE, etc.)
}