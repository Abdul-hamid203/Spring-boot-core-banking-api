package com.example.BankingApplication.Services;

import com.example.BankingApplication.Entities.Roles;
import com.example.BankingApplication.Entities.UsersDetails;
import com.example.BankingApplication.Repositories.UsersDetailsRepo;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OnStartService {
    private final UsersDetailsRepo usersDetailsRepo;
    private final PasswordEncoder passwordEncoder;

    @PostConstruct
    public void createAdmin(){
        UsersDetails user = UsersDetails.builder()
                .username("IM_ADMIN")
                .password(passwordEncoder.encode("IM_ADMIN"))
                .role(Roles.ADMIN)
                .enabled(true)
                .locked(false)
                .build();
        if(usersDetailsRepo.findByUsername(user.getUsername()).isEmpty())
            usersDetailsRepo.save(user);
    }
}
