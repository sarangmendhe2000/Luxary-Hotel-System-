package com.hotel.luxuryhotel.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class RecommendationResponse {
    private Integer roomId;
    private String roomType;
    private double price;
    private String message;
}