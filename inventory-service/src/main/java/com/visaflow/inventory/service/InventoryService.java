package com.visaflow.inventory.service;

import com.visaflow.inventory.dto.CreateProductRequest;
import com.visaflow.inventory.dto.ProductResponse;
import com.visaflow.inventory.dto.ReservationResponse;
import com.visaflow.inventory.dto.ReserveInventoryRequest;
import com.visaflow.inventory.entity.InventoryReservationEntity;
import com.visaflow.inventory.entity.ProductEntity;
import com.visaflow.inventory.entity.ReservationStatus;
import com.visaflow.inventory.repository.InventoryReservationRepository;
import com.visaflow.inventory.repository.ProductRepository;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class InventoryService {
    private final ProductRepository products;
    private final InventoryReservationRepository reservations;

    public InventoryService(ProductRepository products, InventoryReservationRepository reservations) {
        this.products = products;
        this.reservations = reservations;
    }

    @Transactional
    public ProductResponse createProduct(CreateProductRequest request) {
        if (products.existsByProductCode(request.productCode())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Product code is already registered");
        }
        return toResponse(products.save(
                new ProductEntity(request.productCode(), request.name(), request.availableQuantity())));
    }

    @Transactional(readOnly = true)
    public ProductResponse getProduct(String code) {
        return products.findByProductCode(code).map(InventoryService::toResponse)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));
    }

    @Transactional
    public ReservationResponse reserve(ReserveInventoryRequest request) {
        ProductEntity product = products.findByProductCode(request.productCode())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));
        ReservationStatus status = product.getAvailableQuantity() >= request.quantity()
                ? ReservationStatus.RESERVED : ReservationStatus.REJECTED;
        if (status == ReservationStatus.RESERVED) {
            product.setAvailableQuantity(product.getAvailableQuantity() - request.quantity());
            products.save(product);
        }
        InventoryReservationEntity reservation = reservations.save(new InventoryReservationEntity(
                request.orderId(), request.productCode(), request.quantity(), status));
        return new ReservationResponse(reservation.getId(), reservation.getOrderId(),
                reservation.getProductCode(), reservation.getQuantity(), reservation.getStatus(),
                reservation.getCreatedAt());
    }

    private static ProductResponse toResponse(ProductEntity product) {
        return new ProductResponse(product.getId(), product.getProductCode(),
                product.getName(), product.getAvailableQuantity());
    }
}
