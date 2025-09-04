package com.example.BankingApplication.Dto.Requests;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class TransferRequest {
    @NotNull
    private String from;
    @NotNull
    private String to;
    @NotNull
    private BigDecimal amountTransfer;
    @NotNull
    private String reason;
}
