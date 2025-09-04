package com.example.BankingApplication.Services.Publics;

import com.example.BankingApplication.Dto.Requests.AuthRequest;
import com.example.BankingApplication.Dto.Requests.RegisterRequest;
import com.example.BankingApplication.Dto.Responses.DefaultResponse;

public interface IPublicService {
    DefaultResponse register(RegisterRequest request);
    DefaultResponse login(AuthRequest request);
}
