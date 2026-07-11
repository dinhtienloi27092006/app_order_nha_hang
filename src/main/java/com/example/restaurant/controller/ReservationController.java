package com.example.restaurant.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.example.restaurant.dto.PaymentResponse;
import com.example.restaurant.dto.ReservationRequest;
import com.example.restaurant.entity.TableReservation;
import com.example.restaurant.repository.TableReservationRepository;
import com.example.restaurant.service.ReservationService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/reservations")
@RequiredArgsConstructor
@CrossOrigin
public class ReservationController {

    private final ReservationService reservationService;
    private final TableReservationRepository reservationRepository;

    @PostMapping
    public Map<String, Object> createReservation(@RequestBody ReservationRequest request) {
        if (request.getTableId() == null || request.getArrivalTime() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Thiếu thông tin bàn hoặc thời gian đến");
        }
        if (request.getArrivalTime().isBefore(java.time.LocalDateTime.now())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Thời gian đặt bàn không được ở trong quá khứ!");
        }
        try {
            Integer customerId = request.getCustomerId() != null ? request.getCustomerId() : 1;
            TableReservation reservation = reservationService.createReservation(customerId, request.getTableId(), request.getArrivalTime());
            return Map.of("message", "Đặt bàn thành công", "reservationId", reservation.getId(), "depositAmount", reservation.getDepositAmount());
        } catch (IllegalArgumentException | IllegalStateException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @GetMapping("/table/{tableId}")
    public List<TableReservation> getReservationsForTable(@PathVariable Integer tableId) {
        return reservationRepository.findActiveReservationsForTable(tableId);
    }

    @GetMapping
    public List<TableReservation> getAllReservations() {
        return reservationRepository.findAll();
    }

    @GetMapping("/{reservationId}/payment")
    public PaymentResponse createReservationPaymentQr(@PathVariable Integer reservationId) {
        TableReservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy thông tin đặt bàn"));
        return reservationService.createReservationPayment(reservation);
    }

    @PostMapping("/{reservationId}/confirm")
    public TableReservation confirmReservation(@PathVariable Integer reservationId) {
        TableReservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy đặt bàn"));
        reservation.setStatus("CONFIRMED");
        return reservationRepository.save(reservation);
    }

    @PostMapping("/{reservationId}/cancel")
    public TableReservation cancelReservation(@PathVariable Integer reservationId) {
        TableReservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy đặt bàn"));
        reservation.setStatus("CANCELLED");
        return reservationRepository.save(reservation);
    }

    @DeleteMapping("/{reservationId}")
    public Map<String, String> deleteReservation(@PathVariable Integer reservationId) {
        TableReservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy đặt bàn"));
        reservationRepository.delete(reservation);
        return Map.of("message", "Xóa đặt bàn thành công");
    }
}
