package com.example.BankingApplication.Controllers;

import com.example.BankingApplication.Dto.Requests.AddFundsRequest;
import com.example.BankingApplication.Dto.Requests.OpenAccountRequest;
import com.example.BankingApplication.Dto.Requests.SendMoneyRequest;
import com.example.BankingApplication.Dto.Requests.TransferRequest;
import com.example.BankingApplication.Dto.Responses.AccountInfo;
import com.example.BankingApplication.Dto.Responses.DefaultResponse;
import com.example.BankingApplication.Dto.Responses.DetailProfile;
import com.example.BankingApplication.Entities.Accounts.Account;
import com.example.BankingApplication.Entities.Accounts.Transactions;
import com.example.BankingApplication.Entities.Uploads.UploadFile;
import com.example.BankingApplication.Services.Profiles.IProfileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.AccessDeniedException;
import java.security.Principal;
import java.util.List;

@RequestMapping("/profile")
@RequiredArgsConstructor
//@SecurityRequirement(name = "BearerAuth")
@RestController
@Tag(name = "Secured Customer APIs", description = "Operations related to user profile and banking operations")
public class ProfileController {
    private final IProfileService profileService;

    @PostMapping("/transfer")
    @Operation(summary = "Transfer money between two accounts of same user")
    public ResponseEntity<DefaultResponse> transferFunds(@Valid @RequestBody TransferRequest request,@RequestParam("username") String username) throws AccessDeniedException {
        DefaultResponse response = profileService.transferFunds(request, username);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/send-money")
    @Operation(summary = "Send money between two account of different users")
    public ResponseEntity<DefaultResponse> sendMoney(@RequestBody SendMoneyRequest request, @RequestParam("username") String username) throws AccessDeniedException {
        DefaultResponse response = profileService.sendMoney(request, username);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/deposit")
    @Operation(summary = "Add funds in account")
    public ResponseEntity<DefaultResponse> depositFunds(@RequestBody AddFundsRequest request, @RequestParam("username") String username) throws AccessDeniedException {
        DefaultResponse response = profileService.depositFunds(request, username);
        return ResponseEntity.ok(response);
    }

    @PostMapping(value = "/upload",consumes = {"Multipart/form-data"})
    @Operation(summary = "upload bulk inputs for user specific (currently onlyCSV supported)")
    public ResponseEntity<DefaultResponse> uploadFile(@RequestParam("file") MultipartFile file, @RequestParam("username") String username) throws AccessDeniedException {
        DefaultResponse response = profileService.uploadFile(file, username);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/uploads")
    @Operation(summary = "fetch all uploads entries")
    public ResponseEntity<List<UploadFile>> getUploads(Principal principal) throws AccessDeniedException {
        List<UploadFile> list = profileService.getUploads(principal.getName());
        return ResponseEntity.ok(list);
    }

    @GetMapping("/account/{accountNumber}")
    @Operation(summary = "get account specific account")
    public ResponseEntity<Account> getAccount(@PathVariable String accountNumber, @RequestParam("username") String username) throws AccessDeniedException {
        Account account = profileService.getAccount(accountNumber, username);
        return ResponseEntity.ok(account);
    }

    @PostMapping("/account/open")
    @Operation(summary = "open new account")
    public ResponseEntity<DefaultResponse> openAccount(@Valid  @RequestBody OpenAccountRequest request, @RequestParam("username") String username) throws AccessDeniedException {
        DefaultResponse response = profileService.openAccount(request, username);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/me")
    @Operation(summary = "view user information and all accounts belong to user")
    public ResponseEntity<DetailProfile> myProfile(@RequestParam("username") String username) throws AccessDeniedException {
        DetailProfile profile = profileService.myProfile(username);
        return ResponseEntity.ok(profile);
    }

    @GetMapping("/transactions/{accountNumber}")
    @Operation(summary = "get transactions history for particular account")
    public ResponseEntity<List<Transactions>> getAllTransactions(@PathVariable String accountNumber,@RequestParam("username") String username) throws AccessDeniedException {
        List<Transactions> list = profileService.getAllTransaction(accountNumber, username);
        return ResponseEntity.ok(list);
    }

    @GetMapping("/account-info/{accountNumber}")
    @Operation(summary = "get account information")
    public ResponseEntity<AccountInfo> getAccountInfo(@PathVariable String accountNumber, @RequestParam("username") String username) throws AccessDeniedException {
        AccountInfo accountInfo = profileService.getAccountinfo(accountNumber, username);
        return ResponseEntity.ok(accountInfo);
    }

    @GetMapping("/transactions/debit/{accountNumber}")
    @Operation(summary = "get transactions list filter by debit only transaction")
    public ResponseEntity<List<Transactions>> getDebitOnly(@PathVariable String accountNumber,@RequestParam("username") String username) throws AccessDeniedException {
        List<Transactions> list = profileService.getDebitOnly(accountNumber, username);
        return ResponseEntity.ok(list);
    }

    @GetMapping("/transactions/credit/{accountNumber}")
    @Operation(summary = "get transactions list filter by credit only transaction")
    public ResponseEntity<List<Transactions>> getCreditOnly(@PathVariable String accountNumber,@RequestParam("username") String username) throws AccessDeniedException {
        List<Transactions> list = profileService.getCreditOnly(accountNumber, username);
        return ResponseEntity.ok(list);
    }

    @GetMapping("/transactions/deposit/{accountNumber}")
    @Operation(summary = "get transactions list filter by deposit only transaction")
    public ResponseEntity<List<Transactions>> getDepositOnly(@RequestParam("accountNumber") String accountNumber,@RequestParam("accountUsername") String accountUsername) throws AccessDeniedException {
        return ResponseEntity.ok(profileService.getDepositOnly(accountNumber, accountUsername));
    }
}