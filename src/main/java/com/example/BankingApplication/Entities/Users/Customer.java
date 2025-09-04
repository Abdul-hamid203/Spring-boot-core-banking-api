package com.example.BankingApplication.Entities.Users;

import com.example.BankingApplication.Entities.UsersDetails;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Customer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private String phone;
    private String address;

    @OneToOne(optional = false,fetch = FetchType.LAZY)
    private UsersDetails userDetails;
}
