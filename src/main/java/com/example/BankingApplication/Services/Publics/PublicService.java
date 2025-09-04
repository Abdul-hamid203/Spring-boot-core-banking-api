package com.example.BankingApplication.Services.Publics;

import com.example.BankingApplication.Configs.JwtComponent;
import com.example.BankingApplication.Dto.Requests.AuthRequest;
import com.example.BankingApplication.Dto.Requests.RegisterRequest;
import com.example.BankingApplication.Dto.Responses.DefaultResponse;
import com.example.BankingApplication.Entities.Users.Customer;
import com.example.BankingApplication.Entities.Roles;
import com.example.BankingApplication.Entities.UsersDetails;
import com.example.BankingApplication.Repositories.CustomerRepo;
import com.example.BankingApplication.Repositories.UsersDetailsRepo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Instant;

@Slf4j
@Service
@RequiredArgsConstructor
public class PublicService implements IPublicService {
    private final PasswordEncoder passwordEncoder;
    private final UsersDetailsRepo usersDetailsRepo;
    private final AuthenticationManager authenticationManager;
    private final JwtComponent jwtService;
    private final CustomerRepo customerRepo;

    private Customer convertCustomer(RegisterRequest request) {
        return Customer.builder()
                .name(request.getName())
                .phone(request.getPhone())
                .address(request.getAddress())
                .build();
    }

    private UsersDetails convertCredential(RegisterRequest request){
        return UsersDetails.builder()
                .username(generateUsername())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(Roles.USER)
                .locked(false)
                .enabled(true)
                .build();
    }

    private String generateUsername() {
        String username ;
        do {
            final String buffer = "1234567890";
            StringBuilder builder = new StringBuilder();
            SecureRandom random = new SecureRandom();

            for (int i = 0; i < 8; i ++){
                int index = random.nextInt(buffer.length());
                builder.append(buffer.charAt(index));
            }
            username = builder.toString();
        } while (usersDetailsRepo.findByUsername(username).isPresent());

        return username;
    }

    @Override
    @Transactional
    public DefaultResponse register(RegisterRequest request) {
        log.info("reached here request");
        UsersDetails usersDetails = usersDetailsRepo.save(convertCredential(request));
        Customer customer = convertCustomer(request);
        customer.setUserDetails(usersDetails);
        customerRepo.save(customer);
        return new DefaultResponse(Instant.now().toString(),"","account registered with "+usersDetails.getUsername()+" as username, use it to login");
    }

    @Override
    public DefaultResponse login(AuthRequest request) {
        UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(request.getUsername(),request.getPassword());
        authenticationManager.authenticate(authToken);

        String accessToken = jwtService.getToken(request.getUsername());

        return new DefaultResponse(Instant.now().toString(),"login successfully",accessToken);
    }

}
