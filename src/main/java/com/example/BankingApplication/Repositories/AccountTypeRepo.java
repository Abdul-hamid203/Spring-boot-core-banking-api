package com.example.BankingApplication.Repositories;

import com.example.BankingApplication.Entities.Accounts.AccountType;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AccountTypeRepo extends JpaRepository<AccountType,Long> {
    @Lock(LockModeType.PESSIMISTIC_READ)
    @Query("SELECT c FROM AccountType c WHERE LOWER(c.name) = LOWER(:name)")
    Optional<AccountType> findByNameIgnoreCase(@Param("name") String name);

}
