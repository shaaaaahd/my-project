package org.example.model;

import java.time.LocalDateTime;
import java.util.UUID;

public class BankAccount {
    private UUID id;
    private UUID userId;
    private String bankName;
    private String accountNumber;
    private double balance;
    private String cardNumber;
    private String cardExpiry;
    private String cvv;
    private LocalDateTime createdAt;

    // Constructor كامل
    public BankAccount(UUID id, UUID userId, String bankName, String accountNumber,
                       double balance, String cardNumber, String cardExpiry,
                       String cvv, LocalDateTime createdAt) {
        this.id = id;
        this.userId = userId;
        this.bankName = bankName;
        this.accountNumber = accountNumber;
        this.balance = balance;
        this.cardNumber = cardNumber;
        this.cardExpiry = cardExpiry;
        this.cvv = cvv;
        this.createdAt = createdAt;
    }

    // Constructor لإضافة جديد بدون id و createdAt (بيتنشؤوا تلقائياً)
    public BankAccount(UUID userId, String bankName, String accountNumber,
                       double balance, String cardNumber, String cardExpiry, String cvv) {
        this(UUID.randomUUID(), userId, bankName, accountNumber, balance,
                cardNumber, cardExpiry, cvv, LocalDateTime.now());
    }

    // Getter & Setter
    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public UUID getUserId() { return userId; }
    public void setUserId(UUID userId) { this.userId = userId; }

    public String getBankName() { return bankName; }
    public void setBankName(String bankName) { this.bankName = bankName; }

    public String getAccountNumber() { return accountNumber; }
    public void setAccountNumber(String accountNumber) { this.accountNumber = accountNumber; }

    public double getBalance() { return balance; }
    public void setBalance(double balance) { this.balance = balance; }

    public String getCardNumber() { return cardNumber; }
    public void setCardNumber(String cardNumber) { this.cardNumber = cardNumber; }

    public String getCardExpiry() { return cardExpiry; }
    public void setCardExpiry(String cardExpiry) { this.cardExpiry = cardExpiry; }

    public String getCvv() { return cvv; }
    public void setCvv(String cvv) { this.cvv = cvv; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}