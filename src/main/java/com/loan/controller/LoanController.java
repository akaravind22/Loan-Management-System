package com.loan.controller;

import com.loan.model.LoanApplication;
import com.loan.model.Payment;
import com.loan.service.LoanService;
import com.loan.service.PaymentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * REST endpoints for loan applications and payments.
 * Covers all functionality from Staff and Customer roles.
 */
@RestController
@RequestMapping("/api/loans")
@CrossOrigin(origins = "*")
public class LoanController {

    private final LoanService loanService;
    private final PaymentService paymentService;

    public LoanController(LoanService loanService, PaymentService paymentService) {
        this.loanService = loanService;
        this.paymentService = paymentService;
    }

    // ─── Loan Application ─────────────────────────────────────────────────────

    /**
     * POST /api/loans/apply
     * Applies for a loan – mirrors Staff.processLoanApplication() and Customer.applyForLoan().
     * Body: { userId, loanAmount, loanType, duration, staffType }
     * staffType: "General" | "Home" | "Car" | "Personal" | "Education" | "Business"
     */
    @PostMapping("/apply")
    public ResponseEntity<LoanApplication> applyLoan(@RequestBody Map<String, Object> request) {
        String userId = (String) request.get("userId");
        double loanAmount = ((Number) request.get("loanAmount")).doubleValue();
        String loanType = (String) request.get("loanType");
        int duration = ((Number) request.get("duration")).intValue();
        String staffType = request.containsKey("staffType") ? (String) request.get("staffType") : "General";

        LoanApplication loan = loanService.applyLoan(userId, loanAmount, loanType, duration, staffType);
        return ResponseEntity.status(HttpStatus.CREATED).body(loan);
    }

    /**
     * GET /api/loans
     * Lists all loans – mirrors Admin.viewAllLoans()
     */
    @GetMapping
    public ResponseEntity<List<LoanApplication>> getAllLoans() {
        return ResponseEntity.ok(loanService.getAllLoans());
    }

    /**
     * GET /api/loans/type/{loanType}
     * Lists loans by type – mirrors Staff.viewAllLoans() for a specific department
     */
    @GetMapping("/type/{loanType}")
    public ResponseEntity<List<LoanApplication>> getLoansByType(@PathVariable String loanType) {
        return ResponseEntity.ok(loanService.getLoansByType(loanType));
    }

    /**
     * GET /api/loans/user/{userId}
     * Lists a customer's loans – mirrors Customer.viewMyLoans()
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<LoanApplication>> getLoansByUser(@PathVariable String userId) {
        return ResponseEntity.ok(loanService.getLoansByUser(userId));
    }

    /**
     * GET /api/loans/{applicationId}
     * Loan status – mirrors Customer.checkMyLoanStatus() and Staff.checkLoanStatus()
     */
    @GetMapping("/{applicationId}")
    public ResponseEntity<LoanApplication> getLoanById(@PathVariable String applicationId) {
        return ResponseEntity.ok(loanService.getLoanById(applicationId));
    }

    /**
     * GET /api/loans/{applicationId}/staff/{staffType}
     * Department-aware loan lookup – mirrors Staff.checkLoanStatus() access control.
     */
    @GetMapping("/{applicationId}/staff/{staffType}")
    public ResponseEntity<LoanApplication> getLoanForStaff(
            @PathVariable String applicationId,
            @PathVariable String staffType) {
        return ResponseEntity.ok(loanService.getLoanForStaff(applicationId, staffType));
    }

    /**
     * PUT /api/loans/{applicationId}/status
     * Manually update loan status – mirrors Staff.approveLoan() / Staff.rejectLoan().
     * Body: { status, staffType }
     */
    @PutMapping("/{applicationId}/status")
    public ResponseEntity<LoanApplication> updateLoanStatus(
            @PathVariable String applicationId,
            @RequestBody Map<String, String> request) {
        String status = request.get("status");
        String staffType = request.get("staffType");
        LoanApplication loan = loanService.updateLoanStatus(applicationId, status, staffType);
        return ResponseEntity.ok(loan);
    }

    // ─── Payment ─────────────────────────────────────────────────────────────

    /**
     * POST /api/loans/{applicationId}/pay
     * Processes a payment – mirrors Staff.processPayment() and Customer.makePayment().
     * Body: { amount, paymentMethod, userId, isCustomer }
     */
    @PostMapping("/{applicationId}/pay")
    public ResponseEntity<Payment> makePayment(
            @PathVariable String applicationId,
            @RequestBody Map<String, Object> request) {

        double amount = ((Number) request.get("amount")).doubleValue();
        String paymentMethod = (String) request.get("paymentMethod");
        String requestingUserId = (String) request.get("userId");
        boolean isCustomer = request.containsKey("isCustomer") &&
                Boolean.TRUE.equals(request.get("isCustomer"));

        Payment payment = loanService.processPayment(
                applicationId, amount, paymentMethod, requestingUserId, isCustomer);
        return ResponseEntity.status(HttpStatus.CREATED).body(payment);
    }

    /**
     * GET /api/loans/{applicationId}/payments
     * Payment history for a specific loan.
     */
    @GetMapping("/{applicationId}/payments")
    public ResponseEntity<List<Payment>> getPaymentsByLoan(@PathVariable String applicationId) {
        return ResponseEntity.ok(paymentService.getPaymentsByLoan(applicationId));
    }

    // ─── EMI Calculator ───────────────────────────────────────────────────────

    /**
     * GET /api/loans/calculate-emi?amount=&rate=&months=
     * Mirrors Customer.loanCalculator()
     */
    @GetMapping("/calculate-emi")
    public ResponseEntity<Map<String, Object>> calculateEmi(
            @RequestParam double amount,
            @RequestParam double rate,
            @RequestParam int months) {
        return ResponseEntity.ok(loanService.calculateEmi(amount, rate, months));
    }
}
