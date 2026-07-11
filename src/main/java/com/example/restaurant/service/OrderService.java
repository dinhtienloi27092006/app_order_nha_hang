package com.example.restaurant.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.restaurant.dto.OrderItemRequest;
import com.example.restaurant.dto.OrderRequest;
import com.example.restaurant.entity.Customer;
import com.example.restaurant.entity.Food;
import com.example.restaurant.entity.Order;
import com.example.restaurant.entity.OrderItem;
import com.example.restaurant.entity.PaymentHistory;
import com.example.restaurant.entity.PaymentHistoryItem;
import com.example.restaurant.entity.RestaurantTable;
import com.example.restaurant.repository.CustomerRepository;
import com.example.restaurant.repository.FoodRepository;
import com.example.restaurant.repository.OrderRepository;
import com.example.restaurant.repository.PaymentHistoryRepository;
import com.example.restaurant.repository.RestaurantTableRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final FoodRepository foodRepository;
    private final RestaurantTableRepository tableRepository;
    private final PaymentHistoryRepository paymentHistoryRepository;
    private final CustomerRepository customerRepository;

    @Transactional
    public Order createOrder(OrderRequest request) {

        RestaurantTable table = tableRepository
                .findById(request.getTableId())
                .orElseGet(() -> {
                    RestaurantTable newTable = new RestaurantTable();
                    newTable.setTableNumber(request.getTableId());
                    return tableRepository.save(newTable);
                });

        // Kiểm tra xem bàn có đang bị chiếm bởi tài khoản khác không
        if (request.getCustomerId() != null) {
            Customer customer = customerRepository.findById(request.getCustomerId()).orElse(null);
            if (customer != null && table.getCurrentCustomer() != null && !table.getCurrentCustomer().getId().equals(customer.getId())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Bàn đang được sử dụng!");
            }
        }

        // Kiểm tra xem bàn này đã có Order PENDING chưa
        Order order = orderRepository.findPendingOrderByTableId(request.getTableId())
                .orElseGet(() -> {
                    Order newOrder = new Order();
                    newOrder.setTable(table);
                    newOrder.setStatus("PENDING");
                    newOrder.setTotalPrice(0.0);
                    newOrder.setItems(new ArrayList<>());
                    return newOrder;
                });

        double addedTotal = 0;
        List<OrderItem> allItems = new ArrayList<>(order.getItems());

        for (OrderItemRequest itemRequest : request.getItems()) {

            Food food = foodRepository
                    .findById(itemRequest.getFoodId())
                    .orElseThrow();

            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setFood(food);
            orderItem.setQuantity(itemRequest.getQuantity());

            double subtotal = food.getPrice() * itemRequest.getQuantity();
            orderItem.setSubtotal(subtotal);

            addedTotal += subtotal;

            allItems.add(orderItem);
        }

        if (request.getCustomerId() != null) {
            Customer customer = customerRepository.findById(request.getCustomerId()).orElse(null);
            order.setCustomer(customer);
            if (customer != null) {
                table.setCurrentCustomer(customer);
                tableRepository.save(table);
            }
        }

        // Cập nhật tổng giá
        Double currentTotal = order.getTotalPrice();
        order.setTotalPrice((currentTotal != null ? currentTotal : 0.0) + addedTotal);
        order.setItems(allItems);

        return orderRepository.save(order);
    }

    @Transactional
    public Order confirmPayment(Integer orderId, String paymentMethod) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy order"));

        if (!"PENDING".equalsIgnoreCase(order.getStatus())) {
            throw new IllegalStateException("Order không ở trạng thái PENDING");
        }

        if (order.getCustomer() != null) {
            Customer customer = customerRepository.findById(order.getCustomer().getId()).orElse(null);
            if (customer != null) {
                double spent = order.getTotalPrice() != null ? order.getTotalPrice() : 0.0;
                customer.setTotalSpent((customer.getTotalSpent() != null ? customer.getTotalSpent() : 0.0) + spent);
                int earnedPoints = (int) Math.floor(spent / 1000000.0) * 10;
                customer.setPoints((customer.getPoints() != null ? customer.getPoints() : 0) + earnedPoints);
                customerRepository.save(customer);
            }
        }

        PaymentHistory history = new PaymentHistory();
        history.setTableNumber(order.getTable().getTableNumber());
        history.setPaymentMethod(paymentMethod);
        history.setTotalPrice(order.getTotalPrice());
        history.setPaidAt(LocalDateTime.now());
        history.setNote("Thanh toán đơn hàng");

        if (order.getItems() != null) {
            order.getItems().forEach(orderItem -> {
                PaymentHistoryItem historyItem = new PaymentHistoryItem();
                historyItem.setFoodName(orderItem.getFood().getName());
                historyItem.setQuantity(orderItem.getQuantity());
                historyItem.setSubtotal(orderItem.getSubtotal());
                history.addItem(historyItem);
            });
        }

        paymentHistoryRepository.save(history);
        
        // Giải phóng bàn ăn
        RestaurantTable table = order.getTable();
        if (table != null) {
            table.setCurrentCustomer(null);
            tableRepository.save(table);
        }

        orderRepository.delete(order);
        return order;
    }
}