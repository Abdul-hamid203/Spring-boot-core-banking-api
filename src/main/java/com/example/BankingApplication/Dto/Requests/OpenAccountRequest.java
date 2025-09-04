package com.example.BankingApplication.Dto.Requests;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class OpenAccountRequest {
    @NotNull
    private String type;
    @NotNull
    private String currency;
}
