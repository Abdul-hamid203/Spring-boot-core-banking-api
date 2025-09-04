package com.example.BankingApplication.Entities.Exchanges;

import com.example.BankingApplication.Entities.Accounts.Transactions;
import com.example.BankingApplication.Entities.UsersDetails;
import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Data
public class ExchangePanel {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @OneToOne(fetch = FetchType.EAGER,optional = false)
    @JoinColumn(name = "sender_id",nullable = false)
    private Transactions from;
    @OneToOne(fetch = FetchType.EAGER,optional = false)
    @JoinColumn(name = "receiver_id",nullable = false)
    private Transactions to;
    @Column(nullable = false)
    private BigDecimal amount;
    @Column(nullable = false)
    private BigDecimal totalCharges;
    private ExchangeStatus status;
    @ManyToOne(targetEntity = UsersDetails.class)
    private UsersDetails approver;

    @CreationTimestamp
    private LocalDateTime createdAt;
    @UpdateTimestamp
    private LocalDateTime acceptedAt;

}
