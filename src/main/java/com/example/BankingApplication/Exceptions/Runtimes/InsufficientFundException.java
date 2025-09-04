package com.example.BankingApplication.Exceptions.Runtimes;

public class InsufficientFundException extends RuntimeException {
    public InsufficientFundException(String message) {
        super(message);
    }
}
