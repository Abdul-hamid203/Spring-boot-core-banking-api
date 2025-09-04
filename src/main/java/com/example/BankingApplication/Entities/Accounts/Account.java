package com.example.BankingApplication.Entities.Accounts;

import com.example.BankingApplication.Entities.Users.Customer;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Data
@Table(uniqueConstraints = {
        @UniqueConstraint(columnNames = {"customer_id", "currency_id", "type_id"})
})
public class Account {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @JsonIgnore
    @ManyToOne(targetEntity = Customer.class,optional = false)
    @JoinColumn(name = "customer_id")
    private Customer customer;
    @ManyToOne(targetEntity = AccountType.class)
    @JoinColumn(name = "type_id",updatable = false)
    private AccountType type = null;
    @Column(nullable = false,length = 32,name = "account_number",updatable = false)
    private String accountNumber;
    @ManyToOne(targetEntity = Currencies.class)
    @JoinColumn(name = "currency_id",updatable = false)
    private Currencies currency = null;
    private BigDecimal balance = BigDecimal.ZERO;

    @CreationTimestamp
    @Column(updatable = false,nullable = false)
    private LocalDateTime createdAt;
    @UpdateTimestamp
    private LocalDateTime updatedAt;

}
