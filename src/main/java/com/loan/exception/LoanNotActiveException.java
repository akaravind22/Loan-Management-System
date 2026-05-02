package com.loan.exception;

public class LoanNotActiveException extends RuntimeException {
    public LoanNotActiveException(String message) {
        super(message);
    }
}
