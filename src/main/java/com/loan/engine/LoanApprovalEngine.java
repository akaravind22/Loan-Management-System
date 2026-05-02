package com.loan.engine;

import com.loan.model.User;
import org.springframework.stereotype.Component;

/**
 * Loan approval rules ported 1-to-1 from the original LoanApprovalEngine.java.
 * No logic changes – only made it a Spring @Component.
 */
@Component
public class LoanApprovalEngine {

    public boolean approveLoan(User user, double loanAmount, String loanType) {
        if (user.getCreditScore() < 600) {
            return false;
        }

        if ((user.getExistingDebts() / user.getAnnualIncome()) > 0.4) {
            return false;
        }

        if (loanType.equals("Home")) {
            return user.getCreditScore() >= 700 && user.getAnnualIncome() >= loanAmount * 2;
        } else if (loanType.equals("Car")) {
            return user.getCreditScore() >= 650 && user.getAnnualIncome() >= loanAmount * 2;
        } else if (loanType.equals("Personal")) {
            return user.getCreditScore() >= 620 && user.getAnnualIncome() >= loanAmount * 1.5;
        } else if (loanType.equals("Education")) {
            return user.getCreditScore() >= 600;
        } else if (loanType.equals("Business")) {
            return user.getCreditScore() >= 680 && user.getEmploymentStatus().equals("Self-Employed");
        }

        return false;
    }

    /**
     * Interest rate tiers – preserved exactly from original.
     */
    public double calculateInterestRate(int creditScore) {
        if (creditScore >= 800) return 3.0;
        else if (creditScore >= 750) return 4.0;
        else if (creditScore >= 700) return 5.0;
        else if (creditScore >= 650) return 6.0;
        else if (creditScore >= 600) return 7.0;
        return 9.0;
    }
}
