package com.example.BankingApplication.Entities.Exchanges;

import com.example.BankingApplication.Entities.Accounts.Currencies;
import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
public class ExchangeRates {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false,targetEntity = Currencies.class)
    @JoinColumn(name = "base_currency_id")
    private Currencies baseCurrency;
    @ManyToOne(optional = false,targetEntity = Currencies.class)
    @JoinColumn(name = "quote_currency_id")
    private Currencies quoteCurrency;
    @Column(nullable = false,length = 10)
    private double rate;
}
