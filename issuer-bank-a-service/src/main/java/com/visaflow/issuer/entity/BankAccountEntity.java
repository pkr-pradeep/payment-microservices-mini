package com.visaflow.issuer.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.UUID;

@Entity
@Table(name = "bank_account")
public class BankAccountEntity {
    @Id
    @GeneratedValue
    private UUID id;

    @Column(nullable = false, unique = true, length = 100)
    private String paymentToken;

    @Column(nullable = false)
    private boolean active = true;

    protected BankAccountEntity() {
    }

    public BankAccountEntity(String paymentToken) {
        this.paymentToken = paymentToken;
    }

    public UUID getId() { return id; }
    public boolean isActive() { return active; }
}
