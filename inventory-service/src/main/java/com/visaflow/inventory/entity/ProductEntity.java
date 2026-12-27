package com.visaflow.inventory.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.UUID;

@Entity
@Table(name = "product")
public class ProductEntity {
    @Id
    @GeneratedValue
    private UUID id;

    @Column(nullable = false, unique = true, length = 80)
    private String productCode;

    @Column(nullable = false, length = 160)
    private String name;

    @Column(nullable = false)
    private int availableQuantity;

    protected ProductEntity() {
    }

    public ProductEntity(String productCode, String name, int availableQuantity) {
        this.productCode = productCode;
        this.name = name;
        this.availableQuantity = availableQuantity;
    }

    public UUID getId() { return id; }
    public String getProductCode() { return productCode; }
    public String getName() { return name; }
    public int getAvailableQuantity() { return availableQuantity; }
    public void setAvailableQuantity(int availableQuantity) { this.availableQuantity = availableQuantity; }
}
