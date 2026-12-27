package com.visaflow.order.service;

import com.visaflow.contracts.CreateOrderRequest;
import com.visaflow.contracts.OrderItemRequest;
import com.visaflow.contracts.OrderResponse;
import com.visaflow.contracts.PaymentStatus;
import com.visaflow.order.entity.OrderEntity;
import com.visaflow.order.entity.OrderItemEntity;
import com.visaflow.order.repository.OrderRepository;
import java.math.BigDecimal;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class OrderService {
    private static final Logger log = LoggerFactory.getLogger(OrderService.class);
    private final OrderRepository orders;

    public OrderService(OrderRepository orders) {
        this.orders = orders;
    }

    @Transactional
    public OrderResponse create(CreateOrderRequest request) {
        BigDecimal total = request.items().stream()
                .map(item -> item.unitPrice().multiply(BigDecimal.valueOf(item.quantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        if (total.precision() - total.scale() > 15 || total.scale() > 4) {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.BAD_REQUEST, "Order total exceeds supported precision");
        }
        OrderEntity order = new OrderEntity(request.customerReference(), total);
        request.items().forEach(item -> order.addItem(
                new OrderItemEntity(item.productCode(), item.quantity(), item.unitPrice())));
        OrderResponse response = toResponse(orders.save(order));
        log.info("Created order {} for customer reference {}", response.orderId(), request.customerReference());
        return response;
    }

    @Transactional(readOnly = true)
    public OrderResponse get(UUID id) {
        return orders.findById(id).map(OrderService::toResponse)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));
    }

    @Transactional
    public OrderResponse updateStatus(UUID id, PaymentStatus status) {
        OrderEntity order = orders.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));
        order.setStatus(status);
        OrderResponse response = toResponse(orders.save(order));
        log.info("Updated order {} status to {}", id, status);
        return response;
    }

    private static OrderResponse toResponse(OrderEntity order) {
        return new OrderResponse(order.getId(), order.getCustomerReference(),
                order.getItems().stream()
                        .map(item -> new OrderItemRequest(item.getProductCode(), item.getQuantity(), item.getUnitPrice()))
                        .toList(),
                order.getTotalAmount(), order.getStatus(), order.getCreatedAt(), order.getUpdatedAt());
    }
}
