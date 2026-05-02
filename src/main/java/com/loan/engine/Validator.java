package com.loan.engine;

import org.springframework.stereotype.Component;

/**
 * Validation helpers – ported 1-to-1 from the original engine/Validator.java.
 * All regex and range rules are unchanged.
 */
@Component
public class Validator {

    public static boolean isValidEmail(String email) {
        if (email == null || email.trim().isEmpty()) return false;
        return email.matches("^[\\w.+\\-]+@[\\w\\-]+(\\.[\\w\\-]+)*\\.[a-zA-Z]{2,}$");
    }

    public static boolean isValidCreditScore(int score) {
        return score >= 300 && score <= 900;
    }

    public static boolean isValidIncome(double income) {
        return income > 0;
    }

    public static boolean isValidDebt(double debt) {
        return debt >= 0;
    }

    public static boolean isValidLoanAmount(double amount) {
        return amount > 0;
    }

    public static boolean isValidDuration(int months) {
        return months >= 6 && months <= 360;
    }

    public static boolean isValidYearsAtCompany(int years) {
        return years >= 0 && years <= 60;
    }

    public static boolean isValidName(String name) {
        if (name == null || name.trim().isEmpty()) return false;
        return name.trim().matches("[a-zA-Z ]+");
    }
}
