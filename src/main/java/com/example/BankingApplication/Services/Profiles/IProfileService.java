package com.example.BankingApplication.Services.Profiles;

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
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.AccessDeniedException;
import java.util.List;

public interface IProfileService {
    DefaultResponse transferFunds(TransferRequest request, String user) throws AccessDeniedException;
    DefaultResponse sendMoney(SendMoneyRequest request, String user) throws AccessDeniedException;
    DefaultResponse depositFunds(AddFundsRequest request, String user) throws AccessDeniedException;
    DefaultResponse uploadFile(MultipartFile file,String username) throws AccessDeniedException;
    List<UploadFile> getUploads(String username) throws AccessDeniedException;

    Account getAccount(String accountNumber, String user) throws AccessDeniedException;
    DefaultResponse openAccount(OpenAccountRequest request, String user) throws AccessDeniedException;
    DetailProfile myProfile(String username) throws AccessDeniedException;
    List<Transactions> getAllTransaction(String accountNumber, String user) throws AccessDeniedException;
    AccountInfo getAccountinfo(String accountNumber, String user) throws AccessDeniedException;
    List<Transactions> getDebitOnly(String accountNumber,String user) throws AccessDeniedException;
    List<Transactions> getCreditOnly(String accountNumber,String user) throws AccessDeniedException;
    List<Transactions> getDepositOnly(String accountNumber,String user) throws AccessDeniedException;
}
