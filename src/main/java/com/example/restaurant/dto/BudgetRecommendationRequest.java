package com.example.restaurant.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BudgetRecommendationRequest {
    private double budget;
    private Integer numberOfPeople;
    private String preferences; // tùy chọn: "healthy", "fast", "popular", etc.
}
