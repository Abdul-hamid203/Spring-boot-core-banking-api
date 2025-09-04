package com.example.BankingApplication.Dto.Responses;

import com.example.BankingApplication.Entities.Accounts.Account;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class DetailProfile {
    private Long id;
    private String name;
    private String phone;
    private String address;

    List<Account> accounts = new ArrayList<>();
}
