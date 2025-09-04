package com.example.BankingApplication.Repositories;

import com.example.BankingApplication.Entities.UsersDetails;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UsersDetailsRepo extends JpaRepository<UsersDetails,Long> {
    Optional<UsersDetails> findByUsername(String username);
}
