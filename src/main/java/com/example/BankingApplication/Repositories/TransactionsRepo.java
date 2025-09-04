package com.example.BankingApplication.Repositories;
import com.example.BankingApplication.Entities.Accounts.Account;
import com.example.BankingApplication.Entities.Accounts.TransactionType;
import com.example.BankingApplication.Entities.Accounts.Transactions;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TransactionsRepo extends JpaRepository<Transactions,Long> {
    @Lock(LockModeType.PESSIMISTIC_READ)
    @Query("SELECT t FROM Transactions t WHERE t.account = :account")
    List<Transactions> findAllTransactionByAccount(@Param("account") Account accounts);

    @Lock(LockModeType.PESSIMISTIC_READ)
    @Query("SELECT t FROM Transactions t WHERE t.account = :account AND t.type = :type")
    List<Transactions> findAllTransactionByAccountAndType(@Param("account") Account account, @Param("type") TransactionType type);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT t FROM Transactions t WHERE t.id = :id")
    Transactions findTransactionByTransactionId(@Param("id") Long id);


    @Query("SELECT t FROM Transactions t WHERE t.account = :account AND t.type = 'DEBIT'")
    List<Transactions> findAllDebitTransactions(@Param("account") Account account);

    @Query("SELECT t FROM Transactions t WHERE t.account = :account AND t.type = 'CREDIT'")
    List<Transactions> findAllCreditTransactions(@Param("account") Account account);

    @Query("SELECT t FROM Transactions t WHERE t.account = :account AND t.type = 'DEPOSIT'")
    List<Transactions> findAllDepositTransactions(@Param("account") Account account);
}
