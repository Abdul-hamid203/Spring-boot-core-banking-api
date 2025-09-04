package com.example.BankingApplication.Repositories;

import com.example.BankingApplication.Entities.Users.Customer;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CustomerRepo extends JpaRepository<Customer,Long> {
    @Lock(LockModeType.PESSIMISTIC_READ)
    @Query("SELECT m FROM Customer m WHERE m.userDetails.username = :username")
    Optional<Customer> findCustomerByUserName(@Param("username") String username);
}
