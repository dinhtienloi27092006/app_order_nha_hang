package com.example.restaurant.controller;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import com.example.restaurant.entity.RestaurantTable;
import com.example.restaurant.entity.Customer;
import com.example.restaurant.entity.TableReservation;
import com.example.restaurant.repository.RestaurantTableRepository;
import com.example.restaurant.repository.CustomerRepository;
import com.example.restaurant.repository.TableReservationRepository;
import com.example.restaurant.service.ReservationService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/tables")
@RequiredArgsConstructor
@CrossOrigin
public class TableController {

    private final RestaurantTableRepository tableRepository;
    private final CustomerRepository customerRepository;
    private final TableReservationRepository reservationRepository;
    private final ReservationService reservationService;

    @GetMapping
    public List<Map<String, Object>> getTables() {
        LocalDateTime now = LocalDateTime.now();
        return tableRepository.findAll().stream()
                .map(table -> {
                    Map<String, Object> entry = new HashMap<>();
                    entry.put("id", table.getId());
                    entry.put("tableNumber", table.getTableNumber());
                    entry.put("qrCode", table.getQrCode());

                    // Xác định trạng thái bàn
                    if (table.getCurrentCustomer() != null) {
                        entry.put("status", "OCCUPIED");
                        entry.put("occupiedById", table.getCurrentCustomer().getId());
                        entry.put("occupiedByUsername", table.getCurrentCustomer().getUsername());
                        entry.put("occupiedByFullName", table.getCurrentCustomer().getFullName());
                    } else {
                        List<TableReservation> activeReservations = reservationRepository.findActiveReservationsForTable(table.getId());
                        boolean isReservedSoon = activeReservations.stream().anyMatch(r -> {
                            LocalDateTime arrival = r.getArrivalTime();
                            if (arrival == null) return false;
                            return !arrival.isBefore(now) && arrival.isBefore(now.plusHours(2));
                        });

                        if (isReservedSoon) {
                            entry.put("status", "RESERVED");
                        } else {
                            entry.put("status", "FREE");
                        }
                    }
                    return entry;
                })
                .collect(Collectors.toList());
    }

    @GetMapping("/available")
    public List<Map<String, Object>> getAvailableTables(@RequestParam(required = false) String at) {
        LocalDateTime target = at == null || at.isBlank() ? LocalDateTime.now() : LocalDateTime.parse(at);
        return tableRepository.findAll().stream()
                .map(table -> {
                    Map<String, Object> entry = new HashMap<>();
                    entry.put("id", table.getId());
                    entry.put("tableNumber", table.getTableNumber());
                    entry.put("available", reservationService.isTableAvailable(table.getId(), target));
                    return entry;
                })
                .collect(Collectors.toList());
    }

    @PostMapping("/{tableId}/use")
    public Map<String, String> useTable(@PathVariable Integer tableId, @RequestParam Integer customerId) {
        RestaurantTable table = tableRepository.findById(tableId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy bàn"));
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy khách hàng"));

        // 1. Kiểm tra xem bàn có đang được tài khoản khác sử dụng hay không
        if (table.getCurrentCustomer() != null && !table.getCurrentCustomer().getId().equals(customerId)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Bàn này đang được sử dụng bởi tài khoản khách hàng khác!");
        }

        // 2. Kiểm tra nếu bàn được đặt trước đó 2h (khách hàng khác đặt)
        LocalDateTime now = LocalDateTime.now();
        List<TableReservation> activeReservations = reservationRepository.findActiveReservationsForTable(tableId);
        boolean isReservedSoonForOthers = activeReservations.stream().anyMatch(r -> {
            LocalDateTime arrival = r.getArrivalTime();
            if (arrival == null) return false;
            boolean isWithin2Hours = !arrival.isBefore(now) && arrival.isBefore(now.plusHours(2));
            boolean isDifferentCustomer = r.getCustomer() == null || !r.getCustomer().getId().equals(customerId);
            return isWithin2Hours && isDifferentCustomer;
        });

        if (isReservedSoonForOthers) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Bàn này đã có khách đặt trước trong vòng 2 giờ tới, không thể sử dụng!");
        }

        // 3. Giải phóng bàn cũ mà khách hàng này đang sử dụng (nếu có)
        Optional<RestaurantTable> previousTable = tableRepository.findByCurrentCustomer(customer);
        if (previousTable.isPresent() && !previousTable.get().getId().equals(tableId)) {
            RestaurantTable prev = previousTable.get();
            prev.setCurrentCustomer(null);
            tableRepository.save(prev);
        }

        // 4. Gán bàn mới cho khách hàng
        table.setCurrentCustomer(customer);
        tableRepository.save(table);

        return Map.of("message", "Đã chọn bàn thành công");
    }

    @PostMapping("/{tableId}/release")
    public Map<String, String> releaseTable(@PathVariable Integer tableId, @RequestParam Integer customerId) {
        RestaurantTable table = tableRepository.findById(tableId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy bàn"));

        if (table.getCurrentCustomer() != null && table.getCurrentCustomer().getId().equals(customerId)) {
            table.setCurrentCustomer(null);
            tableRepository.save(table);
        }

        return Map.of("message", "Đã rời bàn thành công");
    }

    @PostMapping("/{tableId}/force-release")
    public Map<String, String> forceReleaseTable(@PathVariable Integer tableId) {
        RestaurantTable table = tableRepository.findById(tableId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy bàn"));
        table.setCurrentCustomer(null);
        tableRepository.save(table);
        return Map.of("message", "Đã giải phóng bàn thành công");
    }
}
