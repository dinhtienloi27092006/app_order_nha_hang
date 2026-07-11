package com.example.restaurant.controller;

import java.util.Map;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.example.restaurant.entity.Customer;
import com.example.restaurant.entity.Order;
import com.example.restaurant.entity.TableReservation;
import com.example.restaurant.repository.CustomerRepository;
import com.example.restaurant.repository.OrderRepository;
import com.example.restaurant.repository.TableReservationRepository;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/customers")
@RequiredArgsConstructor
@CrossOrigin
public class CustomerController {

    private final CustomerRepository customerRepository;
    private final OrderRepository orderRepository;
    private final TableReservationRepository tableReservationRepository;

    @GetMapping("/{customerId}")
    public Map<String, Object> getProfile(@PathVariable Integer customerId) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy khách hàng"));
        return Map.of(
                "id", customer.getId(),
                "username", customer.getUsername(),
                "fullName", customer.getFullName(),
                "phone", customer.getPhone(),
                "points", customer.getPoints(),
                "totalSpent", customer.getTotalSpent(),
                "role", customer.getRole());
    }

    @DeleteMapping("/{customerId}")
    public Map<String, String> deleteCustomer(@PathVariable Integer customerId) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy khách hàng"));

        if ("ADMIN".equals(customer.getRole())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Không thể xóa tài khoản Admin");
        }

        // Dissociate orders (gỡ liên kết đơn hàng)
        List<Order> orders = orderRepository.findByCustomer(customer);
        if (orders != null) {
            for (Order order : orders) {
                order.setCustomer(null);
                orderRepository.save(order);
            }
        }

        // Dissociate reservations (gỡ liên kết bàn đặt)
        List<TableReservation> reservations = tableReservationRepository.findByCustomer(customer);
        if (reservations != null) {
            for (TableReservation res : reservations) {
                res.setCustomer(null);
                tableReservationRepository.save(res);
            }
        }

        customerRepository.delete(customer);
        return Map.of("message", "Đã xóa tài khoản khách hàng thành công");
    }
}
