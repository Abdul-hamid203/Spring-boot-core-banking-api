package com.example.BankingApplication.Controllers;

import com.example.BankingApplication.Dto.Requests.AuthRequest;
import com.example.BankingApplication.Dto.Requests.RegisterRequest;
import com.example.BankingApplication.Services.Publics.IPublicService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/public")
@Tag(name = "Public APIs", description = "Operations related to user profile and banking")
public class PublicController {
    private final IPublicService publicService;

    @PostMapping("/register")
    @Operation(summary = "register new user")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest request){
        return ResponseEntity.ok(publicService.register(request));
    }

    @PostMapping("/login")
    @Operation(summary = "authentication entry login")
    public ResponseEntity<?> login(@Valid @RequestBody AuthRequest request) {
        return ResponseEntity.ok(publicService.login(request));
    }
}
