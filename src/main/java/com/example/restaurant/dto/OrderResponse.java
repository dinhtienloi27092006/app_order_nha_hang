package com.example.restaurant.dto;

import java.time.LocalDateTime;
import java.util.List;

import com.example.restaurant.entity.Order;
import com.example.restaurant.entity.OrderItem;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class OrderResponse {
    private Integer id;
    private Integer tableId;
    private Integer tableNumber;
    private Integer customerId;
    private String customerName;
    private Double totalPrice;
    private String status;
    private LocalDateTime createdAt;
    private List<OrderItemResponse> items;

    public static OrderResponse fromEntity(Order order) {
        return OrderResponse.builder()
                .id(order.getId())
                .tableId(order.getTable() != null ? order.getTable().getId() : null)
                .tableNumber(order.getTable() != null ? order.getTable().getTableNumber() : null)
                .customerId(order.getCustomer() != null ? order.getCustomer().getId() : null)
                .customerName(order.getCustomer() != null ? order.getCustomer().getFullName() : null)
                .totalPrice(order.getTotalPrice())
                .status(order.getStatus())
                .createdAt(order.getCreatedAt())
                .items(order.getItems() == null ? List.of() : order.getItems().stream()
                        .map(OrderItemResponse::fromEntity)
                        .toList())
                .build();
    }

    @Data
    @Builder
    public static class OrderItemResponse {
        private Integer id;
        private Integer foodId;
        private String foodName;
        private Integer quantity;
        private Double subtotal;
        private boolean done;

        public static OrderItemResponse fromEntity(OrderItem item) {
            return OrderItemResponse.builder()
                    .id(item.getId())
                    .foodId(item.getFood() != null ? item.getFood().getId() : null)
                    .foodName(item.getFood() != null ? item.getFood().getName() : null)
                    .quantity(item.getQuantity())
                    .subtotal(item.getSubtotal())
                    .done(item.isDone())
                    .build();
        }
    }
}
