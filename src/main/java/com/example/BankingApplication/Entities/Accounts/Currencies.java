package com.example.BankingApplication.Entities.Accounts;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
public class Currencies {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true,nullable = false)
    private String name;
}
