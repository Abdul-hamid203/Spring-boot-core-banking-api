package com.example.BankingApplication.Entities.Accounts;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
public class AccountType {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(length = 10,nullable = false,unique = true)
    private String name;
    private String description;

    // AKIBA,AMANA,SAFE
}
