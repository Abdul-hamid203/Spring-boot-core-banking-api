package com.example.BankingApplication.Services;

import com.example.BankingApplication.Repositories.UsersDetailsRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UsersDetailService implements UserDetailsService{
    private final UsersDetailsRepo usersDetailsRepo;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return usersDetailsRepo.findByUsername(username).orElseThrow(()-> new UsernameNotFoundException("username not found"));
    }
}
