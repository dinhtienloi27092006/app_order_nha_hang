package com.example.restaurant.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RecommendationOption {
    private String strategyName;
    private String description;
    private List<FoodRecommendation> foods;
    private double totalPrice;
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FoodRecommendation {
        private Integer foodId;
        private String foodName;
        private double price;
        private String category;
        private int quantity;
    }
}
