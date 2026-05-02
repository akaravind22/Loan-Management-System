package com.loan.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

/**
 * JPA Entity for User – preserves every field from the original User.java model.
 * IDs are now generated using a sequential strategy that mirrors UserIdGenerator (USR00001).
 */
@Entity
@Table(name = "users")
public class User {

    @Id
    @Column(name = "user_id", nullable = false, unique = true, length = 20)
    private String userId;

    @Column(nullable = false, unique = true)
    private String username;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false)
    private String role; // "ADMIN", "STAFF", "CUSTOMER"

    @NotBlank(message = "Name must not be blank")
    @Pattern(regexp = "[a-zA-Z ]+", message = "Name must contain only letters and spaces")
    @Column(nullable = false)
    private String name;

    @NotBlank(message = "Email must not be blank")
    @Email(message = "Invalid email format")
    @Column(nullable = false, unique = true)
    private String email;

    @Positive(message = "Annual income must be positive")
    @Column(nullable = false)
    private double annualIncome;

    @Min(value = 300, message = "Credit score must be at least 300")
    @Max(value = 900, message = "Credit score must be at most 900")
    @Column(nullable = false)
    private int creditScore;

    @NotBlank(message = "Employment status is required")
    @Column(nullable = false)
    private String employmentStatus;   // "Employed" | "Self-Employed"

    private String companyName;
    private String jobRole;
    private String jobDepartment;

    @Min(value = 0, message = "Years at company cannot be negative")
    @Max(value = 60, message = "Years at company cannot exceed 60")
    private int yearsAtCompany;

    @PositiveOrZero(message = "Existing debts cannot be negative")
    @Column(nullable = false)
    private double existingDebts;

    @Column(nullable = false)
    private String registrationDate;

    // ─── Constructors ──────────────────────────────────────────────────────────

    public User() {}

    public User(String userId, String username, String password, String role, String name, String email, double annualIncome,
                int creditScore, String employmentStatus,
                String companyName, String jobRole, String jobDepartment,
                int yearsAtCompany, double existingDebts, String registrationDate) {
        this.userId = userId;
        this.username = username;
        this.password = password;
        this.role = role;
        this.name = name;
        this.email = email;
        this.annualIncome = annualIncome;
        this.creditScore = creditScore;
        this.employmentStatus = employmentStatus;
        this.companyName = companyName;
        this.jobRole = jobRole;
        this.jobDepartment = jobDepartment;
        this.yearsAtCompany = yearsAtCompany;
        this.existingDebts = existingDebts;
        this.registrationDate = registrationDate;
    }

    // ─── Getters & Setters ─────────────────────────────────────────────────────

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public double getAnnualIncome() { return annualIncome; }
    public void setAnnualIncome(double annualIncome) { this.annualIncome = annualIncome; }

    public int getCreditScore() { return creditScore; }
    public void setCreditScore(int creditScore) { this.creditScore = creditScore; }

    public String getEmploymentStatus() { return employmentStatus; }
    public void setEmploymentStatus(String employmentStatus) { this.employmentStatus = employmentStatus; }

    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }

    public String getJobRole() { return jobRole; }
    public void setJobRole(String jobRole) { this.jobRole = jobRole; }

    public String getJobDepartment() { return jobDepartment; }
    public void setJobDepartment(String jobDepartment) { this.jobDepartment = jobDepartment; }

    public int getYearsAtCompany() { return yearsAtCompany; }
    public void setYearsAtCompany(int yearsAtCompany) { this.yearsAtCompany = yearsAtCompany; }

    public double getExistingDebts() { return existingDebts; }
    public void setExistingDebts(double existingDebts) { this.existingDebts = existingDebts; }

    public String getRegistrationDate() { return registrationDate; }
    public void setRegistrationDate(String registrationDate) { this.registrationDate = registrationDate; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
}
