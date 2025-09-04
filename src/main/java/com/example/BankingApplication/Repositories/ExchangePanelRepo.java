package com.example.BankingApplication.Repositories;

import com.example.BankingApplication.Entities.Exchanges.ExchangePanel;
import com.example.BankingApplication.Entities.Exchanges.ExchangeStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ExchangePanelRepo extends JpaRepository<ExchangePanel,Long> {
    @Lock(LockModeType.PESSIMISTIC_READ)
    @Query("SELECT a FROM ExchangePanel a WHERE a.status = :status")
    List<ExchangePanel> findAllByExchangeStatus(@Param("status") ExchangeStatus exchangeStatus);

    @Lock(LockModeType.PESSIMISTIC_READ)
    @Query("SELECT a FROM ExchangePanel a WHERE a.status = :status AND a.approver =:approver")
    List<ExchangePanel> findAllByExchangeStatusAndApprover(@Param("approver")String username, @Param("status") ExchangeStatus exchangeStatus);
}
