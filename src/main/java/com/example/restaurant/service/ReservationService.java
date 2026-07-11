package com.example.restaurant.service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.restaurant.dto.PaymentResponse;
import com.example.restaurant.entity.Customer;
import com.example.restaurant.entity.RestaurantTable;
import com.example.restaurant.entity.TableReservation;
import com.example.restaurant.repository.CustomerRepository;
import com.example.restaurant.repository.RestaurantTableRepository;
import com.example.restaurant.repository.TableReservationRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ReservationService {

    private final TableReservationRepository reservationRepository;
    private final RestaurantTableRepository tableRepository;
    private final CustomerRepository customerRepository;
    private final MomoService momoService;

    @Transactional(readOnly = true)
    public boolean isTableAvailable(Integer tableId, LocalDateTime arrivalTime) {
        RestaurantTable table = tableRepository.findById(tableId).orElse(null);
        if (table == null) {
            return false;
        }

        // Nếu bàn đang được khách dùng, không được phép đặt bàn
        if (table.getCurrentCustomer() != null) {
            return false;
        }

        List<TableReservation> activeReservations = reservationRepository.findActiveReservationsForTable(tableId);
        return activeReservations.stream().noneMatch(r -> !isReservationTimeCompatible(arrivalTime, r.getArrivalTime()));
    }

    @Transactional(readOnly = true)
    public boolean isReservationTimeCompatible(LocalDateTime requestedArrival, LocalDateTime existingArrival) {
        if (requestedArrival == null || existingArrival == null) {
            return false;
        }
        long minutesBetween = Math.abs(java.time.Duration.between(existingArrival, requestedArrival).toMinutes());
        return minutesBetween >= 120; // 2 hours buffer (120 minutes)
    }

    @Transactional
    public TableReservation createReservation(Integer customerId, Integer tableId, LocalDateTime arrivalTime) {
        if (arrivalTime == null) {
            throw new IllegalArgumentException("Thời gian đến là bắt buộc");
        }
        if (arrivalTime.isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Thời gian đặt bàn không được ở trong quá khứ!");
        }

        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy khách hàng"));
        RestaurantTable table = tableRepository.findById(tableId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy bàn"));

        if (!isTableAvailable(tableId, arrivalTime)) {
            throw new IllegalStateException("Bàn này đã có khách đặt trước trong khoảng thời gian phù hợp");
        }

        List<TableReservation> customerReservations = reservationRepository.findPendingReservationsByCustomer(customerId);
        boolean overlaps = customerReservations.stream().anyMatch(r -> !isReservationTimeCompatible(arrivalTime, r.getArrivalTime()));
        if (overlaps) {
            throw new IllegalStateException("Khách hàng này đã có lịch đặt bàn trong khung thời gian 2 tiếng");
        }

        TableReservation reservation = new TableReservation();
        reservation.setTable(table);
        reservation.setCustomer(customer);
        reservation.setReservationTime(LocalDateTime.now());
        reservation.setArrivalTime(arrivalTime);
        reservation.setDepositAmount(500000.0);
        reservation.setStatus("PENDING");
        return reservationRepository.save(reservation);
    }

    @Transactional(readOnly = true)
    public Optional<TableReservation> getActiveReservation(Integer reservationId) {
        return reservationRepository.findById(reservationId);
    }

    @Transactional(readOnly = true)
    public PaymentResponse createReservationPayment(TableReservation reservation) {
        return momoService.createReservationPayment(reservation);
    }
}
