package com.example.BankingApplication.Dto.Requests;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ExchangeRequest {
    @NotNull
    @Size(min = 3,max = 3)
    private String baseCurrencyName;
    @NotNull
    @Size(min = 3,max = 3)
    private String quoteCurrencyName;
    @NotNull
    @DecimalMin(value = "0.01")
    private double rate;
}
