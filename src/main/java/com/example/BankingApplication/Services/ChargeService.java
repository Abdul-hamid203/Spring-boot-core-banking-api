package com.example.BankingApplication.Services;

import com.example.BankingApplication.Entities.Accounts.TransactionType;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

import static com.example.BankingApplication.Entities.Accounts.TransactionType.DEBIT;
import static com.example.BankingApplication.Entities.Accounts.TransactionType.WITHDRAWAL;
import static java.math.RoundingMode.FLOOR;

@Service
public class ChargeService {
    @Value("${spring.configurations.account.taxes-percent}")
    private double taxPercent;
    @Value("${spring.configurations.account.charges-percent}")
    private double chargePercent;

    public BigDecimal computeCharges(BigDecimal amountTransfer, TransactionType transactionType){
        switch (transactionType){
            case DEBIT, WITHDRAWAL -> {
                return amountTransfer
                        .multiply(BigDecimal.valueOf(chargePercent))
                        .divide(BigDecimal.valueOf(100),2, FLOOR);
            }

            case null, default -> {
                return BigDecimal.ZERO;
            }
        }
    }

    public BigDecimal computeTaxes(BigDecimal amountTransfer){
        return amountTransfer
                .multiply(BigDecimal.valueOf(taxPercent))
                .divide(BigDecimal.valueOf(100),2, FLOOR);
    }

}
