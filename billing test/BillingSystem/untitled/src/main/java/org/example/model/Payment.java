package org.example.model;

import java.time.LocalDateTime;
import java.util.UUID;
public class Payment {

    private UUID id;                  // معرف فريد
    private UUID userId;              // FK للمستخدم
    private UUID billId;              // FK للفاتورة
    private String paymentMethod;     // visa / mastercard / fake-bank
    private String cardLastDigits;    // آخر 4 أرقام
    private LocalDateTime paidAt;     // تاريخ الدفع
    private String status;            // success / failed

    public Payment() {}

    public Payment(UUID id, UUID userId, UUID billId, String paymentMethod, String cardLastDigits, LocalDateTime paidAt, String status) {
        this.id = id;
        this.userId = userId;
        this.billId = billId;
        this.paymentMethod = paymentMethod;
        this.cardLastDigits = cardLastDigits;
        this.paidAt = paidAt;
        this.status = status;
    }

    public Payment(UUID userId, UUID billId, String paymentMethod, String cardLastDigits, String status) {
        this.userId = userId;
        this.billId = billId;
        this.paymentMethod = paymentMethod;
        this.cardLastDigits = cardLastDigits;
        this.status = status;
        this.paidAt = LocalDateTime.now();
    }

    // --- Getters & Setters ---
    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public UUID getUserId() { return userId; }
    public void setUserId(UUID userId) { this.userId = userId; }

    public UUID getBillId() { return billId; }
    public void setBillId(UUID billId) { this.billId = billId; }

    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }

    public String getCardLastDigits() { return cardLastDigits; }
    public void setCardLastDigits(String cardLastDigits) { this.cardLastDigits = cardLastDigits; }

    public LocalDateTime getPaidAt() { return paidAt; }
    public void setPaidAt(LocalDateTime paidAt) { this.paidAt = paidAt; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
