package com.loan.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

/**
 * JPA Entity for LoanApplication.
 * All business logic (calculateEMI, makePayment, getOutstandingAmount) is preserved
 * exactly from the original LoanApplication.java.
 */
@Entity
@Table(name = "loan_applications")
public class LoanApplication {

    @Id
    @Column(name = "application_id", nullable = false, unique = true, length = 12)
    private String applicationId;

    @NotBlank
    @Column(nullable = false)
    private String userId;

    @NotBlank
    @Column(nullable = false)
    private String userName;

    @Positive(message = "Loan amount must be positive")
    @Column(nullable = false)
    private double loanAmount;

    @NotBlank
    @Column(nullable = false)
    private String loanType;   // Home | Car | Personal | Education | Business

    @Min(value = 6, message = "Duration must be at least 6 months")
    @Max(value = 360, message = "Duration cannot exceed 360 months")
    @Column(nullable = false)
    private int duration;

    @NotBlank
    @Column(nullable = false)
    private String status;     // Approved | Rejected

    @Column(nullable = false)
    private double interestRate;

    @NotBlank
    @Column(nullable = false)
    private String applicationDate;

    @Column(nullable = false)
    private double emiAmount;

    @Column(nullable = false)
    private int remainingMonths;

    @Column(nullable = false)
    private double paidAmount;

    @Column(nullable = false)
    private boolean isActive;

    // ─── Constructors ──────────────────────────────────────────────────────────

    public LoanApplication() {}

    public LoanApplication(String applicationId, String userId, String userName,
                           double loanAmount, String loanType, int duration,
                           String status, double interestRate, String applicationDate) {
        this.applicationId = applicationId;
        this.userId = userId;
        this.userName = userName;
        this.loanAmount = loanAmount;
        this.loanType = loanType;
        this.duration = duration;
        this.status = status;
        this.interestRate = interestRate;
        this.applicationDate = applicationDate;
        // Preserved from original constructor
        this.emiAmount = status.equals("Approved") ? calculateEMI() : 0;
        this.remainingMonths = duration;
        this.paidAmount = 0;
        this.isActive = status.equals("Approved");
    }

    // ─── Business Logic (preserved exactly from original) ──────────────────────

    /**
     * Calculates monthly EMI using compound interest formula.
     * Identical to original LoanApplication.calculateEMI().
     */
    public double calculateEMI() {
        double monthlyRate = interestRate / 12 / 100;
        double emi = (loanAmount * monthlyRate * Math.pow(1 + monthlyRate, duration)) /
                (Math.pow(1 + monthlyRate, duration) - 1);
        return emi;
    }

    /**
     * Processes a payment on this loan.
     * Preserves all original validation logic from LoanApplication.makePayment().
     */
    public void makePayment(double amount) {
        if (!isActive) {
            throw new IllegalStateException("Loan is not active!");
        }
        if (amount <= 0) {
            throw new IllegalArgumentException("Payment amount must be positive!");
        }
        double totalPayable = calculateEMI() * duration;
        double remaining = totalPayable - paidAmount;
        if (amount > remaining) {
            throw new IllegalArgumentException("Payment exceeds remaining amount!");
        }
        paidAmount += amount;
        remainingMonths--;
        if (remainingMonths <= 0) {
            isActive = false;
        }
    }

    /**
     * Returns how much is still owed.
     * Preserved from original LoanApplication.getOutstandingAmount().
     */
    public double getOutstandingAmount() {
        return (calculateEMI() * duration) - paidAmount;
    }

    // ─── Getters & Setters ─────────────────────────────────────────────────────

    public String getApplicationId() { return applicationId; }
    public void setApplicationId(String applicationId) { this.applicationId = applicationId; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }

    public double getLoanAmount() { return loanAmount; }
    public void setLoanAmount(double loanAmount) { this.loanAmount = loanAmount; }

    public String getLoanType() { return loanType; }
    public void setLoanType(String loanType) { this.loanType = loanType; }

    public int getDuration() { return duration; }
    public void setDuration(int duration) { this.duration = duration; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public double getInterestRate() { return interestRate; }
    public void setInterestRate(double interestRate) { this.interestRate = interestRate; }

    public String getApplicationDate() { return applicationDate; }
    public void setApplicationDate(String applicationDate) { this.applicationDate = applicationDate; }

    public double getEmiAmount() { return emiAmount; }
    public void setEmiAmount(double emiAmount) { this.emiAmount = emiAmount; }

    public int getRemainingMonths() { return remainingMonths; }
    public void setRemainingMonths(int remainingMonths) { this.remainingMonths = remainingMonths; }

    public double getPaidAmount() { return paidAmount; }
    public void setPaidAmount(double paidAmount) { this.paidAmount = paidAmount; }

    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }
}
