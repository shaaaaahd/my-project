package org.example.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public class Bill {
    private UUID id;
    private UUID userId;
    private UUID billerId;
    private UUID serviceId;
    private String accountReference;
    private BigDecimal amount;
    private LocalDate dueDate;
    private String status;  // "unpaid", "paid", "overdue"
    private LocalDateTime createdAt;
    // Constructor
    public Bill(UUID id, UUID userId, UUID billerId, UUID serviceId, String accountReference, BigDecimal amount, LocalDate dueDate, String status, LocalDateTime createdAt) {
        this.id = id;
        this.userId = userId;
        this.billerId = billerId;
        this.serviceId = serviceId;
        this.accountReference = accountReference;
        this.amount = amount;
        this.dueDate = dueDate;
        this.status = status;
        this.createdAt = createdAt;
    }

    // Getters and Setters
    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    public UUID getBillerId() {
        return billerId;
    }

    public void setBillerId(UUID billerId) {
        this.billerId = billerId;
    }

    public UUID getServiceId() {
        return serviceId;
    }

    public void setServiceId(UUID serviceId) {
        this.serviceId = serviceId;
    }

    public String getAccountReference() {
        return accountReference;
    }

    public void setAccountReference(String accountReference) {
        this.accountReference = accountReference;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
