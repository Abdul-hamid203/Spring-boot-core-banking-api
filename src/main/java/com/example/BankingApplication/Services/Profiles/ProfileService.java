package com.example.BankingApplication.Services.Profiles;

import com.example.BankingApplication.Dto.Requests.AddFundsRequest;
import com.example.BankingApplication.Dto.Requests.OpenAccountRequest;
import com.example.BankingApplication.Dto.Requests.SendMoneyRequest;
import com.example.BankingApplication.Dto.Requests.TransferRequest;
import com.example.BankingApplication.Dto.Responses.AccountInfo;
import com.example.BankingApplication.Dto.Responses.DefaultResponse;
import com.example.BankingApplication.Dto.Responses.DetailProfile;
import com.example.BankingApplication.Entities.Accounts.*;
import com.example.BankingApplication.Entities.Exchanges.ExchangePanel;
import com.example.BankingApplication.Entities.Exchanges.ExchangeRates;
import com.example.BankingApplication.Entities.Exchanges.ExchangeStatus;
import com.example.BankingApplication.Entities.Uploads.UploadFile;
import com.example.BankingApplication.Entities.Users.Customer;
import com.example.BankingApplication.Entities.UsersDetails;
import com.example.BankingApplication.Exceptions.Runtimes.FileReaderException;
import com.example.BankingApplication.Exceptions.Runtimes.InsufficientFundException;
import com.example.BankingApplication.Exceptions.Runtimes.NotFoundException;
import com.example.BankingApplication.Repositories.*;
import com.example.BankingApplication.Services.ChargeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.AccessDeniedException;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class ProfileService implements IProfileService {
    private final AccountRepo accountRepo;
    private final ExchangeRateRepo exchangeRateRepo;
    private final TransactionsRepo transactionsRepo;
    private final AccountTypeRepo accountTypeRepo;
    private final UsersDetailsRepo usersDetailsRepo;
    private final UploadsRepo uploadsRepo;
    private final CurrencyRepo currencyRepo;
    private final CustomerRepo customerRepo;
    private final ExchangePanelRepo exchangePanelRepo;
    private final BulkUploadService bulkUploadService;
    private final ChargeService chargeService;

    private String generateAccountNumber() {
        String number;
        do {
            final String buffer = "1234567890";
            StringBuilder builder = new StringBuilder();
            SecureRandom random = new SecureRandom();

            for (int i = 0; i < 14; i ++){
                int index = random.nextInt(buffer.length());
                builder.append(buffer.charAt(index));
            }
            number = builder.toString();
        } while (accountRepo.findAccountByAccountNumber(number).isPresent());

        return number;
    }

    @Override
    @Transactional
    public DefaultResponse transferFunds(TransferRequest request, String sender) throws AccessDeniedException {
        UsersDetails usersDetails = usersDetailsRepo.findByUsername(sender)
                .orElseThrow(() -> new NotFoundException("This customer does not exist"));

        boolean isAdmin = usersDetails.getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals("USER"));

        if (!isAdmin) {
            throw new AccessDeniedException("Access is denied");
        }
        //--
        Account from = accountRepo.findAccountByAccountNumber(request.getFrom()).orElseThrow(()->new NotFoundException("Account "+request.getFrom()+" is not found"));
        Account to = accountRepo.findAccountByAccountNumber(request.getTo()).orElseThrow(()->new NotFoundException("Account "+request.getTo()+" is not found"));

        if(!from.getCustomer().getUserDetails().getUsername().equals(sender))
            throw new IllegalArgumentException("transaction declined, sender account does not belong to you, please use another account");

        if(!to.getCustomer().getUserDetails().getUsername().equals(sender))
            throw new IllegalArgumentException("transaction declined, receiver account you try to send money does not belong to you, use SEND money instead");

        BigDecimal tax = chargeService.computeTaxes(request.getAmountTransfer());
        BigDecimal charge = chargeService.computeCharges(request.getAmountTransfer(), TransactionType.CREDIT);

        final String defaultReason = "Due to transfer funds";

        if(from.getBalance().compareTo(request.getAmountTransfer().add(tax)) < 0)
            throw new InsufficientFundException("Insufficient balance, please make sure you have enough balance and try again!");

        if(from.getAccountNumber().equals(to.getAccountNumber()))
            throw new InsufficientFundException("Can not transfer fund in same account, please make sure you use different accounts and try again!");

        BigDecimal transferAmount = request.getAmountTransfer();

        if(!(from.getCurrency().equals(to.getCurrency()))){
            Currencies base = currencyRepo.findByNameIgnoreCase(from.getCurrency().getName()).orElseThrow(()-> new NotFoundException("Sender currency not found in exchange"));
            Currencies quote = currencyRepo.findByNameIgnoreCase(to.getCurrency().getName()).orElseThrow(()-> new NotFoundException("Sender currency not found in exchange"));
            ExchangeRates exchange = exchangeRateRepo.findByBaseCurrencyAndQuoteCurrency(base, quote)
                    .orElseThrow(()-> new NotFoundException(base.getName()+" from currency and "+quote.getName()+" to currency not found in exchange")); //please add currency in exchange before setting rate changes
            transferAmount = request.getAmountTransfer().multiply(BigDecimal.valueOf(exchange.getRate()));
        }

        Transactions Debits = new Transactions();
        Transactions Credits = new Transactions();
        ExchangePanel exchangePanel = new ExchangePanel();

        Debits.setAccount(from);
        Debits.setAmountTransfer(request.getAmountTransfer());
        Debits.setType(TransactionType.DEBIT);
        Debits.setTaxes(tax);
        Debits.setCharges(charge);
        Debits.setReason(request.getReason().isEmpty()? defaultReason: request.getReason());
        Debits.setBalanceAfter(from.getBalance().subtract(request.getAmountTransfer()));
        Debits.setStatus(ExchangeStatus.COMPLETE);

        Credits.setAccount(to);
        Credits.setAmountTransfer(transferAmount);
        Credits.setType(TransactionType.CREDIT);
        Credits.setTaxes(tax);
        Credits.setCharges(charge);
        Credits.setReason(request.getReason().isEmpty()? defaultReason: request.getReason());
        Credits.setBalanceAfter(to.getBalance().add(transferAmount));
        Credits.setStatus(ExchangeStatus.COMPLETE);

        exchangePanel.setFrom(Debits);
        exchangePanel.setTo(Credits);
        exchangePanel.setAmount(transferAmount);
        exchangePanel.setTotalCharges(tax.add(charge));
        exchangePanel.setStatus(ExchangeStatus.COMPLETE);

        transactionsRepo.save(Debits);
        transactionsRepo.save(Credits);
        exchangePanelRepo.save(exchangePanel);

        Account debitor = new Account();
        Account creditor = new Account();

        debitor.setBalance(debitor.getBalance().subtract(request.getAmountTransfer()));
        creditor.setBalance(creditor.getBalance().add(transferAmount));

        accountRepo.save(debitor);
        accountRepo.save(creditor);

        return new DefaultResponse(Instant.now().toString(),"funds transferred successfully",null);
    }

    @Override
    @Transactional
    public DefaultResponse sendMoney(SendMoneyRequest request, String sender) throws AccessDeniedException {
        UsersDetails usersDetails = usersDetailsRepo.findByUsername(sender)
                .orElseThrow(() -> new NotFoundException("This customer does not exist"));

        boolean isAdmin = usersDetails.getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals("USER"));

        if (!isAdmin) {
            throw new AccessDeniedException("Access is denied");
        }
        //--
        Account from = accountRepo.findAccountByAccountNumber(request.getFrom()).orElseThrow(()->new NotFoundException("Account "+request.getFrom()+" is not found"));
        Account to = accountRepo.findAccountByAccountNumber(request.getTo()).orElseThrow(()->new NotFoundException("Account "+request.getTo()+" is not found"));

        if(!from.getCustomer().getUserDetails().getUsername().equals(sender))
            throw new IllegalArgumentException("transaction declined, this account does not belong to you, please use another account");

        if(to.getCustomer().getUserDetails().getUsername().equals(sender))
            throw new IllegalArgumentException("transaction declined, account you try to send money belong to you, use TRANSFER funds instead");

        BigDecimal tax = chargeService.computeTaxes(request.getAmountTransfer());
        BigDecimal charge = chargeService.computeCharges(request.getAmountTransfer(), TransactionType.CREDIT);

        final String defaultReason = "Due to transfer funds";

        if(from.getBalance().compareTo(request.getAmountTransfer().add(tax)) < 0)
            throw new InsufficientFundException("Insufficient balance, please make sure you have enough balance and try again!");

        if(from.getAccountNumber().equals(to.getAccountNumber()))
            throw new InsufficientFundException("Can not send money in same account, please make sure you use different accounts and try again!");

        BigDecimal transferAmount = request.getAmountTransfer();
        if(!from.getCurrency().getName().equals(to.getCurrency().getName())){
            ExchangeRates exchange = exchangeRateRepo.findByBaseCurrencyAndQuoteCurrency(from.getCurrency(),to.getCurrency())
                    .orElseThrow(()-> new NotFoundException("currencies pair not found"));
            transferAmount = request.getAmountTransfer().multiply(BigDecimal.valueOf(exchange.getRate()));
        }

        Transactions Debits = new Transactions();
        Transactions Credits = new Transactions();
        ExchangePanel exchangePanel = new ExchangePanel();

        Debits.setAccount(from);
        Debits.setAmountTransfer(request.getAmountTransfer());
        Debits.setType(TransactionType.DEBIT);
        Debits.setTaxes(tax);
        Debits.setCharges(charge);
        Debits.setReason(request.getReason().isEmpty()? defaultReason: request.getReason());
        Debits.setBalanceAfter(from.getBalance().subtract(request.getAmountTransfer()));
        Debits.setStatus(ExchangeStatus.PENDING);

        Credits.setAccount(to);
        Credits.setAmountTransfer(transferAmount);
        Credits.setType(TransactionType.CREDIT);
        Credits.setTaxes(tax);
        Credits.setCharges(charge);
        Credits.setReason(request.getReason().isEmpty()? defaultReason: request.getReason());
        Credits.setBalanceAfter(from.getBalance().add(request.getAmountTransfer()));
        Credits.setStatus(ExchangeStatus.PENDING);

        exchangePanel.setFrom(Debits);
        exchangePanel.setTo(Credits);
        exchangePanel.setAmount(transferAmount);
        exchangePanel.setTotalCharges(tax.add(charge));
        exchangePanel.setStatus(ExchangeStatus.PENDING);

        transactionsRepo.save(Debits);
        transactionsRepo.save(Credits);
        exchangePanelRepo.save(exchangePanel);

        return new DefaultResponse(Instant.now().toString(),"money sent successfully",null);
    }

    @Override
    @Transactional
    public DefaultResponse depositFunds(AddFundsRequest request, String sender) throws AccessDeniedException {
        UsersDetails usersDetails = usersDetailsRepo.findByUsername(sender)
                .orElseThrow(() -> new NotFoundException("This customer does not exist"));

        boolean isAdmin = usersDetails.getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals("USER"));

        if (!isAdmin) {
            throw new AccessDeniedException("Access is denied");
        }
        //--
        Account account = accountRepo.findAccountByAccountNumber(request.getAccountNumber()).orElseThrow(()->new NotFoundException("Account "+request.getAccountNumber()+" is not found"));
        account.setBalance(request.getAmount());
        accountRepo.save(account);

        return new DefaultResponse(Instant.now().toString(),"funds added successfully",null);
    }

    @Override
    @Transactional
    public DefaultResponse uploadFile(MultipartFile file,String sender) throws AccessDeniedException {
        UsersDetails usersDetails = usersDetailsRepo.findByUsername(sender)
                .orElseThrow(() -> new NotFoundException("This customer does not exist"));

        boolean isAdmin = usersDetails.getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals("USER"));

        if (!isAdmin) {
            throw new AccessDeniedException("Access is denied");
        }
        //--
        try {
            Customer customer = customerRepo.findCustomerByUserName(sender).orElseThrow(()-> new NotFoundException("customer not found"));
            Set<UploadFile> datasets = bulkUploadService.csvReader(file);
            Set<UploadFile> uploadFileSet = new HashSet<>();
            for (UploadFile uploadFile:datasets){
                uploadFile.setUsersDetails(customer.getUserDetails());
                uploadFileSet.add(uploadFile);
            }
            uploadsRepo.saveAll(uploadFileSet);
            long totalEntries = file.getSize();
            long inserted   = uploadFileSet.size();
            long failed = totalEntries - inserted;

            return new DefaultResponse(Instant.now().toString(),"Total entries : "+totalEntries+" success : "+inserted+" failed : "+failed,null);
        } catch (IOException e) {
            throw new FileReaderException("could not process file due to "+e.getMessage());
        }
    }

    @Override
    @Transactional
    public List<UploadFile> getUploads(String username) throws AccessDeniedException {
        UsersDetails usersDetails = usersDetailsRepo.findByUsername(username)
                .orElseThrow(() -> new NotFoundException("This customer does not exist"));

        boolean isAdmin = usersDetails.getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals("USER"));

        if (!isAdmin) {
            throw new AccessDeniedException("Access is denied");
        }
        //--
        return uploadsRepo.findAllUploadsByUserName(username);
    }

    @Override
    @Transactional
    public Account getAccount(String accountNumber,String sender) throws AccessDeniedException {
        UsersDetails usersDetails = usersDetailsRepo.findByUsername(sender)
                .orElseThrow(() -> new NotFoundException("This customer does not exist"));

        boolean isAdmin = usersDetails.getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals("USER"));

        if (!isAdmin) {
            throw new AccessDeniedException("Access is denied");
        }
        //--
        return accountRepo.findAccountByAccountNumberAndUsername(accountNumber,sender).orElseThrow(()-> new NotFoundException("account not found or not available"));
    }

    @Override
    @Transactional
    public DefaultResponse openAccount(OpenAccountRequest request, String sender) throws AccessDeniedException {
        UsersDetails usersDetails = usersDetailsRepo.findByUsername(sender)
                .orElseThrow(() -> new NotFoundException("This customer does not exist"));

        boolean isAdmin = usersDetails.getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals("USER"));

        if (!isAdmin) {
            throw new AccessDeniedException("Access is denied");
        }
        //--
        Customer customer = customerRepo.findCustomerByUserName(sender).orElseThrow(()-> new NotFoundException("username not found"));
        Currencies currencies = currencyRepo.findByNameIgnoreCase(request.getCurrency()).orElseThrow(()-> new NotFoundException("currency not found or not available"));
        AccountType typeRepo = accountTypeRepo.findByNameIgnoreCase(request.getType()).orElseThrow(()-> new NotFoundException("account type not found or not available"));

        Account account = new Account();
        account.setType(typeRepo);
        account.setCurrency(currencies);
        account.setAccountNumber(generateAccountNumber());
        account.setBalance(BigDecimal.ZERO);
        account.setCustomer(customer);
        if(accountRepo.findByCurrencyAndTypeAndCustomer(currencies,typeRepo,customer).isPresent()) throw new RuntimeException("such account already exist, try to deposit instead");
        accountRepo.save(account);
        return new DefaultResponse(Instant.now().toString(),"account opened successfully",null);
    }

    @Override
    @Transactional
    public DetailProfile myProfile(String sender) throws AccessDeniedException {
        UsersDetails usersDetails = usersDetailsRepo.findByUsername(sender)
                .orElseThrow(() -> new NotFoundException("This customer does not exist"));

        boolean isAdmin = usersDetails.getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals("USER"));

        if (!isAdmin) {
            throw new AccessDeniedException("Access is denied");
        }
        //--
        Customer customer = customerRepo.findCustomerByUserName(sender).orElseThrow(()-> new NotFoundException("username not found"));
        List<Account> accounts = accountRepo.findAllAccountsByCustomerId(customer);

        DetailProfile detailProfile = new DetailProfile();
        detailProfile.setId(customer.getId());
        detailProfile.setName(customer.getName());
        detailProfile.setPhone(customer.getPhone());
        detailProfile.setAddress(customer.getAddress());
        detailProfile.setAccounts(accounts);

        return detailProfile;
    }

    @Override
    @Transactional
    public List<Transactions> getAllTransaction(String accountNumber,String sender) throws AccessDeniedException {
        UsersDetails usersDetails = usersDetailsRepo.findByUsername(sender)
                .orElseThrow(() -> new NotFoundException("This customer does not exist"));

        boolean isAdmin = usersDetails.getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals("USER"));

        if (!isAdmin) {
            throw new AccessDeniedException("Access is denied");
        }
        //--
        Account accounts = accountRepo.findAccountByAccountNumberAndUsername(accountNumber,sender).orElseThrow(()-> new NotFoundException("account not found"));
        return transactionsRepo.findAllTransactionByAccount(accounts);
    }

    @Override
    @Transactional
    public AccountInfo getAccountinfo(String accountNumber, String sender) throws AccessDeniedException {
        UsersDetails usersDetails = usersDetailsRepo.findByUsername(sender)
                .orElseThrow(() -> new NotFoundException("This customer does not exist"));

        boolean isAdmin = usersDetails.getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals("USER"));

        if (!isAdmin) {
            throw new AccessDeniedException("Access is denied");
        }
        //--
        Account accounts = accountRepo.findAccountByAccountNumberAndUsername(accountNumber,sender).orElseThrow(()-> new NotFoundException("account not found"));
        AccountInfo info = new AccountInfo();

        info.setId(accounts.getId());
        info.setType(accounts.getType());
        info.setBalance(accounts.getBalance());
        info.setCurrency(accounts.getCurrency().getName());
        info.setNumber(accounts.getAccountNumber());

        return info;
    }

    @Override
    @Transactional
    public List<Transactions> getDebitOnly(String accountNumber,String sender) throws AccessDeniedException {
        UsersDetails usersDetails = usersDetailsRepo.findByUsername(sender)
                .orElseThrow(() -> new NotFoundException("This customer does not exist"));

        boolean isAdmin = usersDetails.getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals("USER"));

        if (!isAdmin) {
            throw new AccessDeniedException("Access is denied");
        }
        //--
        Account accounts = accountRepo.findAccountByAccountNumberAndUsername(accountNumber,sender).orElseThrow(()-> new NotFoundException("account not found"));
        return transactionsRepo.findAllTransactionByAccountAndType(accounts,TransactionType.DEBIT);
    }

    @Override
    @Transactional
    public List<Transactions> getCreditOnly(String accountNumber,String sender) throws AccessDeniedException {
        UsersDetails usersDetails = usersDetailsRepo.findByUsername(sender)
                .orElseThrow(() -> new NotFoundException("This customer does not exist"));

        boolean isAdmin = usersDetails.getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals("USER"));

        if (!isAdmin) {
            throw new AccessDeniedException("Access is denied");
        }
        //--
        Account accounts = accountRepo.findAccountByAccountNumberAndUsername(accountNumber,sender).orElseThrow(()-> new NotFoundException("account not found"));
        return transactionsRepo.findAllTransactionByAccountAndType(accounts,TransactionType.CREDIT);
    }

    @Override
    @Transactional
    public List<Transactions> getDepositOnly(String accountNumber, String sender) throws AccessDeniedException {
        UsersDetails usersDetails = usersDetailsRepo.findByUsername(sender)
                .orElseThrow(() -> new NotFoundException("This customer does not exist"));

        boolean isAdmin = usersDetails.getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals("USER"));

        if (!isAdmin) {
            throw new AccessDeniedException("Access is denied");
        }
        //--
        Account accounts = accountRepo.findAccountByAccountNumberAndUsername(accountNumber,sender).orElseThrow(()-> new NotFoundException("account not found"));
        return transactionsRepo.findAllTransactionByAccountAndType(accounts,TransactionType.DEPOSIT);
    }
}
