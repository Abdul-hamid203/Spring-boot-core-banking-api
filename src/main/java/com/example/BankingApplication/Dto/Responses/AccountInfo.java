package com.example.BankingApplication.Dto.Responses;

import com.example.BankingApplication.Entities.Accounts.AccountType;
import com.example.BankingApplication.Entities.Accounts.Transactions;
import com.example.BankingApplication.Entities.Users.Customer;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class AccountInfo {
    private Long id;
    private Customer customer;
    private AccountType type;
    private String number;
    private String currency;
    private BigDecimal balance;

    List<Transactions> transactions;
}
