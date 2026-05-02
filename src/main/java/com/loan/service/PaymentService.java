package com.loan.service;

import com.loan.exception.ResourceNotFoundException;
import com.loan.model.Payment;
import com.loan.repository.PaymentRepository;
import com.loan.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class PaymentService {

    private final PaymentRepository paymentRepo;
    private final UserRepository userRepo;

    public PaymentService(PaymentRepository paymentRepo, UserRepository userRepo) {
        this.paymentRepo = paymentRepo;
        this.userRepo = userRepo;
    }

    public List<Payment> getAllPayments() {
        return paymentRepo.findAll();
    }

    public List<Payment> getPaymentsByUser(String userId) {
        if (!userRepo.existsById(userId))
            throw new ResourceNotFoundException("Customer not found: " + userId);
        return paymentRepo.findByUserId(userId);
    }

    public List<Payment> getPaymentsByLoan(String applicationId) {
        return paymentRepo.findByApplicationId(applicationId);
    }

    public Payment getPaymentById(String paymentId) {
        return paymentRepo.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found: " + paymentId));
    }
}
