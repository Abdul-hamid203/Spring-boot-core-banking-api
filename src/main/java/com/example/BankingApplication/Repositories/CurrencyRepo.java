package com.example.BankingApplication.Repositories;

import com.example.BankingApplication.Entities.Accounts.Currencies;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CurrencyRepo extends JpaRepository<Currencies,Long> {
    @Lock(LockModeType.PESSIMISTIC_READ)
    @Query("SELECT c FROM Currencies c WHERE LOWER(c.name) = LOWER(:name)")
    Optional<Currencies> findByNameIgnoreCase(@Param("name") String name);

}
