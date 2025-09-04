package com.example.BankingApplication.Exceptions.Runtimes;

public class NotFoundException extends RuntimeException {
    public NotFoundException(String message) {
        super(message);
    }
}
