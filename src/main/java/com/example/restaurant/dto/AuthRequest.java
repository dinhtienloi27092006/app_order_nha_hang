package com.example.restaurant.dto;

import lombok.Data;

@Data
public class AuthRequest {
    private String username;
    private String password;
    private String phone;
    private String fullName;
}
