package com.example.BankingApplication.Services.Admin;

import com.example.BankingApplication.Dto.Requests.AddTypeRequest;
import com.example.BankingApplication.Dto.Requests.CurrencyRequest;
import com.example.BankingApplication.Dto.Requests.ExchangeRequest;
import com.example.BankingApplication.Dto.Responses.DefaultResponse;
import com.example.BankingApplication.Entities.Accounts.Account;
import com.example.BankingApplication.Entities.Accounts.AccountType;
import com.example.BankingApplication.Entities.Accounts.Currencies;
import com.example.BankingApplication.Entities.Accounts.Transactions;
import com.example.BankingApplication.Entities.Exchanges.ExchangePanel;
import com.example.BankingApplication.Entities.Exchanges.ExchangeRates;
import com.example.BankingApplication.Entities.Exchanges.ExchangeStatus;
import com.example.BankingApplication.Entities.UsersDetails;
import com.example.BankingApplication.Exceptions.Runtimes.NotFoundException;
import com.example.BankingApplication.Repositories.*;
import jakarta.persistence.EntityExistsException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.file.AccessDeniedException;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static com.example.BankingApplication.Entities.Exchanges.ExchangeStatus.*;
import static com.example.BankingApplication.Entities.Roles.ADMIN;

@Service
@RequiredArgsConstructor
public class AdminService implements IAdminService {
    private final AccountRepo accountRepo;
    private final ExchangeRateRepo exchangeRateRepo;
    private final TransactionsRepo transactionsRepo;
    private final AccountTypeRepo accountTypeRepo;
    private final CurrencyRepo currencyRepo;
    private final UsersDetailsRepo usersDetailsRepo;
    private final ExchangePanelRepo exchangePanelRepo;


    @Override
    @Transactional
    public DefaultResponse AddCurrency(List<CurrencyRequest> currency,String username) throws AccessDeniedException {
        UsersDetails usersDetails = usersDetailsRepo.findByUsername(username)
                .orElseThrow(() -> new NotFoundException("This admin does not exist"));

        boolean isAdmin = usersDetails.getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals("ADMIN"));

        if (!isAdmin) {
            throw new AccessDeniedException("Access is denied");
        }

        List<Currencies> all = new ArrayList<>();

        for(CurrencyRequest available :currency){
            if (currencyRepo.findByNameIgnoreCase(available.getName()).isEmpty()){
                Currencies currencies = new Currencies();
                currencies.setName(available.getName().toLowerCase());

                all.add(currencies);
            }
        }
        currencyRepo.saveAll(all);
        return new DefaultResponse(Instant.now().toString(),all.size()+" currencies was added successfully",null);
    }

    @Override
    @Transactional
    public DefaultResponse addExchangeRate(ExchangeRequest request,String username) throws AccessDeniedException {
        UsersDetails usersDetails = usersDetailsRepo.findByUsername(username)
                .orElseThrow(() -> new NotFoundException("This admin does not exist"));

        boolean isAdmin = usersDetails.getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals("ADMIN"));

        if (!isAdmin) {
            throw new AccessDeniedException("Access is denied");
        }

        Currencies base = currencyRepo.findByNameIgnoreCase(request.getBaseCurrencyName()).orElseThrow(()-> new NotFoundException("currency with name "+request.getBaseCurrencyName()+" not found, make sure its available in exchange"));
        Currencies quote = currencyRepo.findByNameIgnoreCase(request.getQuoteCurrencyName()).orElseThrow(()-> new NotFoundException("currency with name "+request.getQuoteCurrencyName()+" not found, make sure its available in exchange"));

        ExchangeRates exchangeRates = new ExchangeRates();
        exchangeRates.setBaseCurrency(base);
        exchangeRates.setQuoteCurrency(quote);
        exchangeRates.setRate(request.getRate());

        exchangeRateRepo.save(exchangeRates);
        return new DefaultResponse(Instant.now().toString(),"exchange rate was added successfully",null);
    }

    @Override
    public DefaultResponse AddAccountType(List<AddTypeRequest> types, String username) throws AccessDeniedException {
        UsersDetails usersDetails = usersDetailsRepo.findByUsername(username)
                .orElseThrow(() -> new NotFoundException("This admin does not exist"));

        boolean isAdmin = usersDetails.getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals("ADMIN"));

        if (!isAdmin) {
            throw new AccessDeniedException("Access is denied");
        }
        List<AccountType> all = new ArrayList<>();

        for(AddTypeRequest available :types){
            AccountType type = new AccountType();
            type.setName(available.getName().toLowerCase());

            all.add(type);
        }
        accountTypeRepo.saveAll(all);
        return new DefaultResponse(Instant.now().toString(),"Account types added successfully",null);
    }

    @Override
    public DefaultResponse lockUserAccount(String username, String admin) throws AccessDeniedException {
        UsersDetails usersDetails = usersDetailsRepo.findByUsername(username)
                .orElseThrow(() -> new NotFoundException("This admin does not exist"));

        boolean isAdmin = usersDetails.getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals("ADMIN"));

        if (!isAdmin) {
            throw new AccessDeniedException("Access is denied");
        }

        UsersDetails user = usersDetailsRepo.findByUsername(username).orElseThrow(()-> new UsernameNotFoundException("user not found"));
        user.setLocked(true);
        usersDetailsRepo.save(user);
        return new DefaultResponse(Instant.now().toString(),"user locked successfully",null);
    }

    @Override
    @Transactional
    public DefaultResponse approveTransaction(Long exchangeId,String username) throws AccessDeniedException {
        UsersDetails usersDetails = usersDetailsRepo.findByUsername(username)
                .orElseThrow(() -> new NotFoundException("This admin does not exist"));

        boolean isAdmin = usersDetails.getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals("ADMIN"));

        if (!isAdmin) {
            throw new AccessDeniedException("Access is denied");
        }
        //---
        ExchangePanel panel = exchangePanelRepo.findById(exchangeId).orElseThrow(()-> new NotFoundException("transaction not found"));

        if (panel.getFrom().getAccount().getCustomer().getUserDetails().getUsername().equals(username))
            throw new IllegalArgumentException("Your account was involved in transaction,You can not approve");

        if (panel.getTo().getAccount().getCustomer().getUserDetails().getUsername().equals(username))
            throw new IllegalArgumentException("Your account was involved in transaction,You can not approve");

        if (!panel.getStatus().equals(PENDING))
            throw new IllegalArgumentException("transaction already approved");

        UsersDetails user = usersDetailsRepo.findByUsername(username).orElseThrow(()-> new UsernameNotFoundException("username not found"));
        panel.setStatus(ACCEPTED);
        panel.setAcceptedAt(LocalDateTime.now());
        panel.setApprover(user);

        Transactions Debits = transactionsRepo.findTransactionByTransactionId(panel.getFrom().getId());
        Transactions Credits = transactionsRepo.findTransactionByTransactionId(panel.getTo().getId());
        Account from = accountRepo.findAccountByAccountId(panel.getFrom().getAccount().getId()).orElseThrow(()->new NotFoundException("sender account "+panel.getFrom().getAccount().getAccountNumber()+" not found"));
        Account to = accountRepo.findAccountByAccountId(panel.getTo().getAccount().getId()).orElseThrow(()->new NotFoundException("receiver account "+panel.getTo().getAccount().getAccountNumber()+" not found"));

        switch (panel.getStatus()){
            case PENDING -> {
                return new DefaultResponse(Instant.now().toString(),"no changes was done in pannel id"+exchangeId,null);
            }
            case ACCEPTED -> {
                // add balance

                Debits.setStatus(ExchangeStatus.COMPLETE);
                Credits.setStatus(ExchangeStatus.COMPLETE);

                from.setBalance(Credits.getBalanceAfter());
                to.setBalance(Debits.getBalanceAfter());

                transactionsRepo.save(Debits);
                transactionsRepo.save(Credits);
                accountRepo.save(from);
                accountRepo.save(to);

                return new DefaultResponse(Instant.now().toString(),"transaction approved successfully",null);
            }
            case REJECTED -> {
                // roll back

                Debits.setStatus(ExchangeStatus.FAILED);
                Credits.setStatus(ExchangeStatus.FAILED);

                from.setBalance(Credits.getAmountTransfer().add(Credits.getBalanceAfter()));
                to.setBalance(Debits.getBalanceAfter().subtract(Debits.getAmountTransfer()));

                transactionsRepo.save(Debits);
                transactionsRepo.save(Credits);
                accountRepo.save(from);
                accountRepo.save(to);

                return new DefaultResponse(Instant.now().toString(),"transaction rejected successfully",null);
            }
        }
        return new DefaultResponse(Instant.now().toString(),"unknown approval transactional request",null);
    }

    @Override
    @Transactional
    public DefaultResponse AddOneCurrency(CurrencyRequest currency,String username) throws AccessDeniedException {
        UsersDetails usersDetails1 = usersDetailsRepo.findByUsername(username)
                .orElseThrow(() -> new NotFoundException("This admin does not exist"));

        boolean isAdmin = usersDetails1.getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals("ADMIN"));

        if (!isAdmin) {
            throw new AccessDeniedException("Access is denied");
        }
        //--

        if(currencyRepo.findByNameIgnoreCase(currency.getName()).isPresent()) throw  new EntityExistsException(currency.getName()+" already exist");
        Currencies currencies = new Currencies();
        currencies.setName(currency.getName().toLowerCase());

        currencyRepo.save(currencies);
        return new DefaultResponse(Instant.now().toString(),currencies.getName()+" was added successfully",null);
    }

    @Override
    @Transactional
    public List<ExchangePanel> TransactionPannel(String username) throws AccessDeniedException {
        UsersDetails usersDetails1 = usersDetailsRepo.findByUsername(username)
                .orElseThrow(() -> new NotFoundException("This admin does not exist"));

        boolean isAdmin = usersDetails1.getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals("ADMIN"));

        if (!isAdmin) {
            throw new AccessDeniedException("Access is denied");
        }
        //--

        return exchangePanelRepo.findAllByExchangeStatus(PENDING);
    }

    @Override
    @Transactional
    public List<ExchangePanel> approved(String username) throws AccessDeniedException {
        UsersDetails usersDetails1 = usersDetailsRepo.findByUsername(username)
                .orElseThrow(() -> new NotFoundException("This admin does not exist"));

        boolean isAdmin = usersDetails1.getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals("ADMIN"));

        if (!isAdmin) {
            throw new AccessDeniedException("Access is denied");
        }
        //--
        return exchangePanelRepo.findAllByExchangeStatusAndApprover(username,COMPLETE);
    }
}
