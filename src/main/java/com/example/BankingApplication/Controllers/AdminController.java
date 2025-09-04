package com.example.BankingApplication.Controllers;

import com.example.BankingApplication.Dto.Requests.AddTypeRequest;
import com.example.BankingApplication.Dto.Requests.CurrencyRequest;
import com.example.BankingApplication.Dto.Requests.ExchangeRequest;
import com.example.BankingApplication.Dto.Responses.DefaultResponse;
import com.example.BankingApplication.Entities.Exchanges.ExchangePanel;
import com.example.BankingApplication.Services.Admin.IAdminService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.nio.file.AccessDeniedException;
import java.util.List;

@RequestMapping("/admin")
@RequiredArgsConstructor
@RestController
@Tag(name = "Secured Admin APIs", description = "Operations related to Administrations, secured for only admin")
public class AdminController {
    private final IAdminService adminService;

    @PostMapping("/currencies/add")
    @Operation(summary = "Add multiple currency in exchange,use {[name:name]} json format")
    public ResponseEntity<DefaultResponse> addCurrency(@RequestBody List<CurrencyRequest> currency,@RequestParam("username") String username) throws AccessDeniedException {
        return ResponseEntity.ok(adminService.AddCurrency(currency,username));
    }

    @PostMapping("/currency/add")
    @Operation(summary = "Add single currency in exchange,use {[name:name]} json format")
    public ResponseEntity<DefaultResponse> addCurrency(@RequestBody CurrencyRequest currency,@RequestParam("username") String username) throws AccessDeniedException {
        return ResponseEntity.ok(adminService.AddOneCurrency(currency,username));
    }

    @PostMapping("/exchange-rate")
    @Operation(summary = "Add inter-currencies rate changes")
    public ResponseEntity<DefaultResponse> addExchangeRate(@RequestBody ExchangeRequest request,@RequestParam("username") String username) throws AccessDeniedException {
        return ResponseEntity.ok(adminService.addExchangeRate(request,username));
    }

    @PostMapping("/account-types")
    @Operation(summary = "Add available accounts types,i.e AMANA,BUSINESS,PERSONAL .....")
    public ResponseEntity<DefaultResponse> addAccountType(@RequestBody List<AddTypeRequest> types, @RequestParam("username") String username) throws AccessDeniedException {
        return ResponseEntity.ok(adminService.AddAccountType(types,username));
    }

    @PostMapping("/account/lock/{username}")
    @Operation(summary = "(Optional)Locking user will prevent access to all their accounts")
    public ResponseEntity<DefaultResponse> lockUserAccount(@PathVariable String username,@RequestParam("username") String admin) throws AccessDeniedException {
        return ResponseEntity.ok(adminService.lockUserAccount(username,admin));
    }

    @PostMapping("/transaction/approve/{exchangeId}")
    @Operation(summary = "Approve the available transactions in exchanges, these transactions only are SEND transaction types")
    public ResponseEntity<DefaultResponse> approveTransaction(@PathVariable Long exchangeId, @RequestParam("username") String username) throws AccessDeniedException {
        return ResponseEntity.ok(adminService.approveTransaction(exchangeId, username));
    }

    @PostMapping("/transaction/approved")
    @Operation(summary = "View all approved transactions in exchange per admin (current user) ---> details for staff not implemented")
    public ResponseEntity<List<ExchangePanel>> approved(@RequestParam("username") String username) throws AccessDeniedException {
        return ResponseEntity.ok(adminService.approved(username));
    }

    @PostMapping("/transaction/panel")
    @Operation(summary = "View all transactions in exchanges with status PENDING")
    public ResponseEntity<List<ExchangePanel>> TransactionPanel(@RequestParam("username") String username) throws AccessDeniedException {
        return ResponseEntity.ok(adminService.TransactionPannel(username));
    }

}
