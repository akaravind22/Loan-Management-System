package com.loan.repository;

import com.loan.model.LoanApplication;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LoanApplicationRepository extends JpaRepository<LoanApplication, String> {
    List<LoanApplication> findByUserId(String userId);
    List<LoanApplication> findByLoanType(String loanType);
    List<LoanApplication> findByStatus(String status);
    long countByStatus(String status);
}
