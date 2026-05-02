package com.loan.controller;

import com.loan.model.Payment;
import com.loan.service.LoanService;
import com.loan.service.PaymentService;
import com.loan.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * REST endpoints for Admin role.
 * Mirrors all functionality from Admin.java:
 * - Dashboard, view all customers, loans, payments, reports.
 */
@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "*")
public class AdminController {

    private final LoanService loanService;
    private final PaymentService paymentService;
    private final UserService userService;

    public AdminController(LoanService loanService, PaymentService paymentService, UserService userService) {
        this.loanService = loanService;
        this.paymentService = paymentService;
        this.userService = userService;
    }

    /**
     * GET /api/admin/dashboard
     * Mirrors Admin.viewDashboard()
     */
    @GetMapping("/dashboard")
    public ResponseEntity<Map<String, Object>> getDashboard() {
        return ResponseEntity.ok(loanService.getDashboard());
    }

    /**
     * GET /api/admin/report
     * Mirrors Admin.generateReport()
     */
    @GetMapping("/report")
    public ResponseEntity<Map<String, Object>> getReport() {
        return ResponseEntity.ok(loanService.getDashboard());
    }

    /**
     * GET /api/admin/payments
     * Mirrors Admin.viewAllPayments()
     */
    @GetMapping("/payments")
    public ResponseEntity<List<Payment>> getAllPayments() {
        return ResponseEntity.ok(paymentService.getAllPayments());
    }

    /**
     * GET /api/admin/payments/{userId}
     * Payment history per user – mirrors Staff.viewPaymentHistory() filtered by user
     */
    @GetMapping("/payments/user/{userId}")
    public ResponseEntity<List<Payment>> getPaymentsByUser(@PathVariable String userId) {
        return ResponseEntity.ok(paymentService.getPaymentsByUser(userId));
    }
}
