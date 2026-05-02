package com.loan.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

/**
 * JPA Entity for Payment – mirrors every field from the original Payment.java model.
 */
@Entity
@Table(name = "payments")
public class Payment {

    @Id
    @Column(name = "payment_id", nullable = false, unique = true, length = 12)
    private String paymentId;

    @NotBlank
    @Column(nullable = false)
    private String applicationId;

    @NotBlank
    @Column(nullable = false)
    private String userId;

    @Positive(message = "Payment amount must be positive")
    @Column(nullable = false)
    private double amount;

    @NotBlank
    @Column(nullable = false)
    private String paymentDate;

    @NotBlank
    @Column(nullable = false)
    private String paymentTime;

    @NotBlank
    @Column(nullable = false)
    private String paymentMethod;   // Cash | Card | Check | Transfer

    @NotBlank
    @Column(nullable = false)
    private String status;          // Success

    @Column(nullable = false)
    private double balanceAfterPayment;

    // ─── Constructors ──────────────────────────────────────────────────────────

    public Payment() {}

    public Payment(String paymentId, String applicationId, String userId,
                   double amount, String paymentDate, String paymentTime,
                   String paymentMethod, String status, double balanceAfterPayment) {
        this.paymentId = paymentId;
        this.applicationId = applicationId;
        this.userId = userId;
        this.amount = amount;
        this.paymentDate = paymentDate;
        this.paymentTime = paymentTime;
        this.paymentMethod = paymentMethod;
        this.status = status;
        this.balanceAfterPayment = balanceAfterPayment;
    }

    // ─── Getters & Setters ─────────────────────────────────────────────────────

    public String getPaymentId() { return paymentId; }
    public void setPaymentId(String paymentId) { this.paymentId = paymentId; }

    public String getApplicationId() { return applicationId; }
    public void setApplicationId(String applicationId) { this.applicationId = applicationId; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }

    public String getPaymentDate() { return paymentDate; }
    public void setPaymentDate(String paymentDate) { this.paymentDate = paymentDate; }

    public String getPaymentTime() { return paymentTime; }
    public void setPaymentTime(String paymentTime) { this.paymentTime = paymentTime; }

    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public double getBalanceAfterPayment() { return balanceAfterPayment; }
    public void setBalanceAfterPayment(double balanceAfterPayment) { this.balanceAfterPayment = balanceAfterPayment; }
}
