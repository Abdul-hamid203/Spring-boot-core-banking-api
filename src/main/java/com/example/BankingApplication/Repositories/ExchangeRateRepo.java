package com.example.BankingApplication.Repositories;

import com.example.BankingApplication.Entities.Accounts.Currencies;
import com.example.BankingApplication.Entities.Exchanges.ExchangeRates;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ExchangeRateRepo extends JpaRepository<ExchangeRates,Long> {
    @Lock(LockModeType.PESSIMISTIC_READ)
    @Query("SELECT e FROM ExchangeRates e WHERE e.baseCurrency = :base AND e.quoteCurrency = :quote")
    Optional<ExchangeRates> findByBaseCurrencyAndQuoteCurrency(@Param("base") Currencies base, @Param("quote") Currencies quote);
}
