package com.example.BankingApplication.Dto.Requests;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class SendMoneyRequest {
    private String from;
    private String to;
    private BigDecimal amountTransfer;
    private String reason;
}
