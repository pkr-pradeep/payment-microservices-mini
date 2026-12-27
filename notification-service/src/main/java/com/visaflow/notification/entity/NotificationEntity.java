package com.visaflow.notification.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "transaction_notification")
public class NotificationEntity {
    @Id
    @GeneratedValue
    private UUID id;

    @Column(nullable = false)
    private UUID transactionId;

    @Column(nullable = false, length = 200)
    private String destination;

    @Column(nullable = false, length = 1000)
    private String message;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private NotificationStatus status;

    @Column(nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    protected NotificationEntity() {
    }

    public NotificationEntity(UUID transactionId, String destination, String message) {
        this.transactionId = transactionId;
        this.destination = destination;
        this.message = message;
        this.status = NotificationStatus.SENT;
    }

    public UUID getId() { return id; }
    public UUID getTransactionId() { return transactionId; }
    public String getDestination() { return destination; }
    public String getMessage() { return message; }
    public NotificationStatus getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
}
