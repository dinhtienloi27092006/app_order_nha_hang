package com.example.restaurant.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.restaurant.entity.TableReservation;

public interface TableReservationRepository extends JpaRepository<TableReservation, Integer> {

    @Query("SELECT r FROM TableReservation r WHERE r.table.id = :tableId AND r.status = 'CONFIRMED'")
    List<TableReservation> findActiveReservationsForTable(@Param("tableId") Integer tableId);

    @Query("SELECT r FROM TableReservation r WHERE r.customer.id = :customerId AND r.status = 'PENDING' ORDER BY r.arrivalTime ASC")
    List<TableReservation> findPendingReservationsByCustomer(@Param("customerId") Integer customerId);

    Optional<TableReservation> findFirstByTableIdAndStatus(Integer tableId, String status);

    List<TableReservation> findByCustomer(com.example.restaurant.entity.Customer customer);
}
