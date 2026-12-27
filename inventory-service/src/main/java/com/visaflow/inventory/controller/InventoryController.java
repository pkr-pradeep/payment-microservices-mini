package com.visaflow.inventory.controller;

import com.visaflow.inventory.dto.CreateProductRequest;
import com.visaflow.inventory.dto.ProductResponse;
import com.visaflow.inventory.dto.ReservationResponse;
import com.visaflow.inventory.dto.ReserveInventoryRequest;
import com.visaflow.inventory.service.InventoryService;
import jakarta.validation.Valid;
import java.net.URI;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api")
public class InventoryController {
    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @PostMapping("/products")
    public ResponseEntity<ProductResponse> createProduct(@Valid @RequestBody CreateProductRequest request) {
        ProductResponse product = inventoryService.createProduct(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{code}")
                .buildAndExpand(product.productCode()).toUri();
        return ResponseEntity.created(location).body(product);
    }

    @GetMapping("/products/{code}")
    public ProductResponse getProduct(@PathVariable("code") String code) {
        return inventoryService.getProduct(code);
    }

    @PostMapping("/reservations")
    @ResponseStatus(HttpStatus.CREATED)
    public ReservationResponse reserve(@Valid @RequestBody ReserveInventoryRequest request) {
        return inventoryService.reserve(request);
    }
}
