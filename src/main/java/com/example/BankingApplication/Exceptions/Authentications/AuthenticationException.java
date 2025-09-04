package com.example.BankingApplication.Exceptions.Authentications;

import com.example.BankingApplication.Dto.Responses.DefaultResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.Instant;

import static jakarta.servlet.http.HttpServletResponse.SC_UNAUTHORIZED;

@Component
@RequiredArgsConstructor
public class AuthenticationException implements AuthenticationEntryPoint {
    private final ObjectMapper mapper;

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response, org.springframework.security.core.AuthenticationException authException) throws IOException, ServletException {
        response.setStatus(SC_UNAUTHORIZED);
        response.setContentType("application/json");
        DefaultResponse defaultResponse = new DefaultResponse(Instant.now().toString(), authException.getMessage(),null);
        ObjectMapper mapper = new ObjectMapper();

        mapper.writeValue(response.getOutputStream(),defaultResponse);
    }
}
