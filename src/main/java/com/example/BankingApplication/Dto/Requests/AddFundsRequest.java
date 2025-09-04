package com.example.BankingApplication.Dto.Requests;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class AddFundsRequest {
    private String AccountNumber;
    private BigDecimal amount;
}
