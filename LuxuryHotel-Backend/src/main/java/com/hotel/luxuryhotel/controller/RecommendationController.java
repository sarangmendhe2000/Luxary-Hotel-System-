package com.hotel.luxuryhotel.controller;

import com.hotel.luxuryhotel.dto.RecommendationRequest;
import com.hotel.luxuryhotel.dto.RecommendationResponse;
import com.hotel.luxuryhotel.service.RecommendationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/recommend")
@RequiredArgsConstructor
public class RecommendationController {

    private final RecommendationService recommendationService;

    @PostMapping
    public List<RecommendationResponse> recommend(
            @RequestBody RecommendationRequest request) {
        return recommendationService.recommendRooms(request);
    }
}