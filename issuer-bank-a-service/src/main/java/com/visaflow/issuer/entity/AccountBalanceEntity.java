package com.visaflow.issuer.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "account_balance")
public class AccountBalanceEntity {
    @Id
    @GeneratedValue
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "account_id", nullable = false, unique = true)
    private BankAccountEntity account;

    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal balance;

    protected AccountBalanceEntity() {
    }

    public AccountBalanceEntity(BankAccountEntity account, BigDecimal balance) {
        this.account = account;
        this.balance = balance;
    }

    public BigDecimal getBalance() { return balance; }
    public void setBalance(BigDecimal balance) { this.balance = balance; }
}
