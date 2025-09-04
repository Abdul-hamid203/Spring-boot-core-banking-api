package com.example.BankingApplication.Exceptions.Authentications;

import com.example.BankingApplication.Dto.Responses.DefaultResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.Instant;

import static jakarta.servlet.http.HttpServletResponse.SC_FORBIDDEN;

@Component
@RequiredArgsConstructor
public class AccessDeniedException implements AccessDeniedHandler {
    private final ObjectMapper mapper;

    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response, org.springframework.security.access.AccessDeniedException accessDeniedException) throws IOException, ServletException {
        response.setStatus(SC_FORBIDDEN);
        response.setContentType("application/json");
        DefaultResponse defaultResponse = new DefaultResponse(Instant.now().toString(), accessDeniedException.getMessage(),null);
        ObjectMapper mapper = new ObjectMapper();

        mapper.writeValue(response.getOutputStream(),defaultResponse);

    }
}
