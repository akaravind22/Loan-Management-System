package com.loan.service;

import com.loan.engine.IdGenerators;
import com.loan.engine.LoanApprovalEngine;
import com.loan.exception.BadRequestException;
import com.loan.exception.LoanNotActiveException;
import com.loan.exception.ResourceNotFoundException;
import com.loan.model.LoanApplication;
import com.loan.model.Payment;
import com.loan.model.User;
import com.loan.repository.LoanApplicationRepository;
import com.loan.repository.PaymentRepository;
import com.loan.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class LoanService {

    private final LoanApplicationRepository loanRepo;
    private final UserRepository userRepo;
    private final PaymentRepository paymentRepo;
    private final LoanApprovalEngine approvalEngine;
    private final IdGenerators idGen;

    private static final List<String> VALID_LOAN_TYPES =
            List.of("Home", "Car", "Personal", "Education", "Business");

    public LoanService(LoanApplicationRepository loanRepo,
                       UserRepository userRepo,
                       PaymentRepository paymentRepo,
                       LoanApprovalEngine approvalEngine,
                       IdGenerators idGen) {
        this.loanRepo = loanRepo;
        this.userRepo = userRepo;
        this.paymentRepo = paymentRepo;
        this.approvalEngine = approvalEngine;
        this.idGen = idGen;
    }

    // ─── Apply / Process Loan ─────────────────────────────────────────────────

    /**
     * Processes a new loan application.
     * Mirrors Staff.processLoanApplication() and Customer.applyForLoan() logic – same
     * approval engine, same interest rate calculation, same status assignment.
     *
     * @param staffType pass "General" when called by a customer or general staff
     */
    public LoanApplication applyLoan(String userId, double loanAmount, String loanType,
                                     int duration, String staffType) {
        // ── Customer lookup ────────────────────────────────────────────────────
        User user = userRepo.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found: " + userId));

        // ── Loan type validation ────────────────────────────────────────────────
        if (!VALID_LOAN_TYPES.contains(loanType)) {
            throw new BadRequestException("Invalid loan type. Must be one of: Home, Car, Personal, Education, Business.");
        }

        // ── Staff department check (mirrors Staff.handlesLoanType) ─────────────
        if (staffType != null && !staffType.equals("General") &&
                !staffType.equalsIgnoreCase(loanType)) {
            throw new BadRequestException(
                    "Access denied: " + loanType + " loan is not under your department (" + staffType + ").");
        }

        // ── Amount & duration validation ──────────────────────────────────────
        if (loanAmount <= 0) throw new BadRequestException("Loan amount must be positive.");
        if (duration < 6 || duration > 360)
            throw new BadRequestException("Duration must be between 6 and 360 months.");

        // --- Manual Approval Start ---
        String status = "Pending";
        double interestRate = approvalEngine.calculateInterestRate(user.getCreditScore());

        String applicationId = idGen.generateLoanId();
        String applicationDate = LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));

        LoanApplication loan = new LoanApplication(
                applicationId, userId, user.getName(),
                loanAmount, loanType, duration,
                status, interestRate, applicationDate
        );

        return loanRepo.save(loan);
    }

    /**
     * Manually updates a loan's status – mirrors Staff.approveLoan() / Staff.rejectLoan().
     */
    public LoanApplication updateLoanStatus(String applicationId, String newStatus, String staffType) {
        LoanApplication loan = getLoanById(applicationId);

        // Department check
        if (!staffType.equals("General") && !staffType.equalsIgnoreCase(loan.getLoanType())) {
            throw new BadRequestException("Access denied: You cannot process " + loan.getLoanType() + " loans.");
        }

        if (!loan.getStatus().equals("Pending")) {
            throw new BadRequestException("Loan " + applicationId + " is already " + loan.getStatus());
        }

        if (!newStatus.equals("Approved") && !newStatus.equals("Rejected")) {
            throw new BadRequestException("Invalid status. Must be Approved or Rejected.");
        }

        loan.setStatus(newStatus);
        if (newStatus.equals("Approved")) {
            loan.setEmiAmount(loan.calculateEMI());
            loan.setActive(true);
        } else {
            loan.setActive(false);
        }

        return loanRepo.save(loan);
    }

    // ─── Get Loans ────────────────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public List<LoanApplication> getAllLoans() {
        return loanRepo.findAll();
    }

    @Transactional(readOnly = true)
    public List<LoanApplication> getLoansByType(String loanType) {
        if (!VALID_LOAN_TYPES.contains(loanType)) {
            throw new BadRequestException("Invalid loan type.");
        }
        return loanRepo.findByLoanType(loanType);
    }

    @Transactional(readOnly = true)
    public List<LoanApplication> getLoansByUser(String userId) {
        if (!userRepo.existsById(userId))
            throw new ResourceNotFoundException("Customer not found: " + userId);
        return loanRepo.findByUserId(userId);
    }

    @Transactional(readOnly = true)
    public LoanApplication getLoanById(String applicationId) {
        return loanRepo.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Loan not found: " + applicationId));
    }

    /**
     * Staff department-aware loan lookup – mirrors Staff.checkLoanStatus().
     */
    @Transactional(readOnly = true)
    public LoanApplication getLoanForStaff(String applicationId, String staffType) {
        LoanApplication loan = getLoanById(applicationId);
        if (!staffType.equals("General") && !staffType.equalsIgnoreCase(loan.getLoanType())) {
            throw new BadRequestException(
                    "Access denied: This " + loan.getLoanType() + " loan is not under your department.");
        }
        return loan;
    }

    // ─── Payment Processing ───────────────────────────────────────────────────

    /**
     * Processes a payment – mirrors Staff.processPayment() and Customer.makePayment().
     * All original validation (active check, positive amount, over-payment guard)
     * is delegated to LoanApplication.makePayment() which is unchanged.
     */
    public Payment processPayment(String applicationId, double amount,
                                  String paymentMethod, String requestingUserId,
                                  boolean isCustomer) {
        LoanApplication loan = getLoanById(applicationId);

        // Customer can only pay their own loan
        if (isCustomer && !loan.getUserId().equals(requestingUserId)) {
            throw new BadRequestException("You can only make payments for your own loans.");
        }

        if (!loan.isActive()) {
            throw new LoanNotActiveException("Loan " + applicationId + " is not active.");
        }

        // ── Business logic from LoanApplication.makePayment() ─────────────────
        loan.makePayment(amount);  // throws IllegalArgumentException on invalid input
        loanRepo.save(loan);

        // ── Build payment record ───────────────────────────────────────────────
        String paymentId = idGen.generatePaymentId();
        String paymentDate = LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        LocalTime now = LocalTime.now();
        String paymentTime = String.format("%02d:%02d:%02d", now.getHour(), now.getMinute(), now.getSecond());

        Payment payment = new Payment(
                paymentId, applicationId, loan.getUserId(),
                amount, paymentDate, paymentTime,
                paymentMethod, "Success", loan.getOutstandingAmount()
        );

        return paymentRepo.save(payment);
    }

    // ─── Dashboard / Reports ──────────────────────────────────────────────────

    /**
     * Admin dashboard – mirrors Admin.viewDashboard() data.
     */
    @Transactional(readOnly = true)
    public Map<String, Object> getDashboard() {
        List<LoanApplication> allLoans = loanRepo.findAll();
        long approved = loanRepo.countByStatus("Approved");
        long rejected = loanRepo.countByStatus("Rejected");
        long totalLoans = loanRepo.count();
        long totalUsers = userRepo.count();
        long totalPayments = paymentRepo.count();

        double totalDisbursed = allLoans.stream()
                .filter(l -> "Approved".equals(l.getStatus()))
                .mapToDouble(LoanApplication::getLoanAmount)
                .sum();

        double totalPaid = allLoans.stream()
                .filter(l -> "Approved".equals(l.getStatus()))
                .mapToDouble(LoanApplication::getPaidAmount)
                .sum();

        double approvalRate = totalLoans > 0 ? (approved * 100.0 / totalLoans) : 0;

        return Map.of(
                "totalCustomers", totalUsers,
                "totalLoans", totalLoans,
                "approvedLoans", approved,
                "rejectedLoans", rejected,
                "approvalRate", String.format("%.2f%%", approvalRate),
                "totalPayments", totalPayments,
                "totalDisbursed", totalDisbursed,
                "totalPaid", totalPaid,
                "outstanding", totalDisbursed - totalPaid
        );
    }

    /**
     * EMI calculator – mirrors Customer.loanCalculator().
     */
    @Transactional(readOnly = true)
    public Map<String, Object> calculateEmi(double loanAmount, double rate, int months) {
        if (loanAmount <= 0) throw new BadRequestException("Loan amount must be positive.");
        if (rate <= 0) throw new BadRequestException("Interest rate must be positive.");
        if (months < 6 || months > 360) throw new BadRequestException("Duration must be 6–360 months.");

        double monthlyRate = rate / 12 / 100;
        double emi = (loanAmount * monthlyRate * Math.pow(1 + monthlyRate, months)) /
                (Math.pow(1 + monthlyRate, months) - 1);

        return Map.of(
                "loanAmount", loanAmount,
                "interestRate", rate,
                "durationMonths", months,
                "monthlyEmi", Math.round(emi * 100.0) / 100.0,
                "totalPayable", Math.round(emi * months * 100.0) / 100.0,
                "totalInterest", Math.round((emi * months - loanAmount) * 100.0) / 100.0
        );
    }
}
