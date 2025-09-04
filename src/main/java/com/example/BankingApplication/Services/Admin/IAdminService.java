package com.example.BankingApplication.Services.Admin;

import com.example.BankingApplication.Dto.Requests.AddTypeRequest;
import com.example.BankingApplication.Dto.Requests.CurrencyRequest;
import com.example.BankingApplication.Dto.Requests.ExchangeRequest;
import com.example.BankingApplication.Dto.Responses.DefaultResponse;
import com.example.BankingApplication.Entities.Exchanges.ExchangePanel;

import java.nio.file.AccessDeniedException;
import java.util.List;

public interface IAdminService {
    DefaultResponse AddCurrency(List<CurrencyRequest> currency,String username) throws AccessDeniedException;
    DefaultResponse addExchangeRate(ExchangeRequest request,String username) throws AccessDeniedException;
    DefaultResponse AddAccountType(List<AddTypeRequest> types, String username) throws AccessDeniedException;
    DefaultResponse lockUserAccount(String user,String username) throws AccessDeniedException;
    DefaultResponse approveTransaction(Long exchangeId,String username) throws AccessDeniedException;
    DefaultResponse AddOneCurrency(CurrencyRequest currency,String username) throws AccessDeniedException;

    List<ExchangePanel> TransactionPannel(String username) throws AccessDeniedException;

    List<ExchangePanel> approved(String username) throws AccessDeniedException;
}
