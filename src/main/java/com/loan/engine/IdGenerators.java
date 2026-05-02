package com.loan.engine;

import com.loan.repository.UserRepository;
import com.loan.repository.LoanApplicationRepository;
import com.loan.repository.PaymentRepository;
import org.springframework.stereotype.Component;

/**
 * ID generators that mirror the original USR/LOAN/PAY pattern but derive the
 * counter from the database so IDs remain unique across restarts.
 */
@Component
public class IdGenerators {

    private final UserRepository userRepo;
    private final LoanApplicationRepository loanRepo;
    private final PaymentRepository paymentRepo;

    public IdGenerators(UserRepository userRepo,
                        LoanApplicationRepository loanRepo,
                        PaymentRepository paymentRepo) {
        this.userRepo = userRepo;
        this.loanRepo = loanRepo;
        this.paymentRepo = paymentRepo;
    }

    /** Generates USR00001, USR00002, … – mirrors UserIdGenerator.generateUserId() */
    public String generateUserId() {
        long count = userRepo.count() + 1;
        return String.format("USR%05d", count);
    }

    /** Generates LOAN000001, LOAN000002, … – mirrors LoanIdGenerator.generateLoanId() */
    public String generateLoanId() {
        long count = loanRepo.count() + 1;
        return String.format("LOAN%06d", count);
    }

    /** Generates PAY0000001, PAY0000002, … – mirrors PaymentIdGenerator.generatePaymentId() */
    public String generatePaymentId() {
        long count = paymentRepo.count() + 1;
        return String.format("PAY%07d", count);
    }
}
