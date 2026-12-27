package com.visaflow.network.entity;

import com.visaflow.contracts.PaymentStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "network_transaction")
public class TransactionEntity {
    @Id
    private UUID id;

    @Column(length = 40)
    private String issuerCode;

    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PaymentStatus status;

    @Column(length = 80)
    private String errorCode;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Column
    private Instant completedAt;

    protected TransactionEntity() {
    }

    public TransactionEntity(UUID id, BigDecimal amount) {
        this.id = id;
        this.amount = amount;
        this.status = PaymentStatus.PROCESSING;
        this.createdAt = Instant.now();
    }

    @PreUpdate
    void onUpdate() {
        if (status != PaymentStatus.PROCESSING) {
            completedAt = Instant.now();
        }
    }

    public UUID getId() { return id; }
    public void setIssuerCode(String issuerCode) { this.issuerCode = issuerCode; }
    public void setStatus(PaymentStatus status) { this.status = status; }
    public void setErrorCode(String errorCode) { this.errorCode = errorCode; }
    public String getIssuerCode() { return issuerCode; }
    public BigDecimal getAmount() { return amount; }
    public PaymentStatus getStatus() { return status; }
    public String getErrorCode() { return errorCode; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getCompletedAt() { return completedAt; }
}
