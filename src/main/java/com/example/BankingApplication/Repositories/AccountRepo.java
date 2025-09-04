package com.example.BankingApplication.Repositories;

import com.example.BankingApplication.Entities.Accounts.Account;
import com.example.BankingApplication.Entities.Accounts.AccountType;
import com.example.BankingApplication.Entities.Accounts.Currencies;
import com.example.BankingApplication.Entities.Users.Customer;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AccountRepo extends JpaRepository<Account,Long> {
    @Lock(LockModeType.PESSIMISTIC_READ)
    @Query("SELECT a FROM Account a WHERE a.accountNumber = :account AND a.customer.userDetails.username = :username")
    Optional<Account> findAccountByAccountNumberAndUsername(@Param("account") String accountNumber, @Param("username") String username);

    @Lock(LockModeType.PESSIMISTIC_READ)
    @Query("SELECT a FROM Account a WHERE a.accountNumber = :accountNumber")
    Optional<Account> findAccountByAccountNumber(@Param("accountNumber") String accountNumber);

    @Lock(LockModeType.PESSIMISTIC_READ)
    @Query("SELECT a FROM Account a WHERE a.customer = :customer")
    List<Account> findAllAccountsByCustomerId(@Param("customer") Customer customer);

    @Lock(LockModeType.PESSIMISTIC_READ)
    @Query("SELECT a FROM Account a WHERE a.id = :id")
    Optional<Account> findAccountByAccountId(@Param("id")Long id);

    @Lock(LockModeType.PESSIMISTIC_READ)
    @Query("SELECT a FROM Account a WHERE a.currency = :currency AND a.type = :type AND a.customer =:customer")
    Optional<Account> findByCurrencyAndTypeAndCustomer(@Param("currency") Currencies currencies,@Param("type") AccountType typeRepo,@Param("customer") Customer customer);
}
