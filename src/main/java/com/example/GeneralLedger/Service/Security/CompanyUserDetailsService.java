package com.example.GeneralLedger.Service.Security;

import com.example.GeneralLedger.Model.Security.UserPrinciple;
import com.example.GeneralLedger.Model.Users;
import com.example.GeneralLedger.Repository.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

@Service
public class CompanyUserDetailsService implements UserDetailsService {


    private final UserRepository userRepo;

    public CompanyUserDetailsService(UserRepository userRepo) {
        this.userRepo = userRepo;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Users user = userRepo.findByUserName(username).orElseThrow(() -> new RuntimeException("User not found"));
        return new UserPrinciple(user);
    }
}