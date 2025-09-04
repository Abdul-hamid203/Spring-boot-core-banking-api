package com.example.BankingApplication.Entities.Accounts;

import com.example.BankingApplication.Entities.Exchanges.ExchangeStatus;
import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Data
public class Transactions {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Enumerated(value = EnumType.STRING)
    private TransactionType type;
    @Column(nullable = false)
    private BigDecimal amountTransfer;
    @Column(nullable = false)
    private BigDecimal taxes;
    @Column(nullable = false)
    private BigDecimal charges;
    private String reason;
    @Column(nullable = false)
    private BigDecimal BalanceAfter;
    private ExchangeStatus status;
    @ManyToOne(optional = false,targetEntity = Account.class)
    private Account account;

    @CreationTimestamp
    private LocalDateTime createdAt;
    @UpdateTimestamp
    private LocalDateTime updatedAt;

}
