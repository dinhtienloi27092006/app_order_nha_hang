package com.example.restaurant.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BudgetRecommendationResponse {
    private double budget;
    private List<RecommendationOption> options;
    private String explanation;
}
