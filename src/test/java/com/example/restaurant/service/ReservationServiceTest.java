package com.example.restaurant.service;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

class ReservationServiceTest {

    private final ReservationService reservationService = new ReservationService(null, null, null, null);

    @Test
    void shouldRejectReservationWithinTwoHoursOfExistingReservation() {
        LocalDateTime existingArrival = LocalDateTime.of(2026, 6, 25, 18, 0);
        LocalDateTime requestedArrival = LocalDateTime.of(2026, 6, 25, 19, 30); // 1.5 hours difference

        assertFalse(reservationService.isReservationTimeCompatible(requestedArrival, existingArrival));
    }

    @Test
    void shouldAllowReservationAtLeastTwoHoursApart() {
        LocalDateTime existingArrival = LocalDateTime.of(2026, 6, 25, 18, 0);
        LocalDateTime requestedArrival = LocalDateTime.of(2026, 6, 25, 20, 0); // 2 hours difference

        assertTrue(reservationService.isReservationTimeCompatible(requestedArrival, existingArrival));
    }
}
