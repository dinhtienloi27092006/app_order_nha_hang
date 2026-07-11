package com.example.restaurant.dto;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class ReservationRequest {
    private Integer tableId;
    private Integer customerId;
    private LocalDateTime arrivalTime;
}