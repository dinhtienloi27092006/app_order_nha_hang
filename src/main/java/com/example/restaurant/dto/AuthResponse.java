package com.example.restaurant.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AuthResponse {
    private Integer customerId;
    private String username;
    private String role;
    private String message;
    private Integer points;
    private Double totalSpent;
    private String phone;
}
