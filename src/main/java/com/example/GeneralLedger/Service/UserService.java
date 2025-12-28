package com.example.GeneralLedger.Service;

import com.example.GeneralLedger.Model.Users;
import com.example.GeneralLedger.Repository.UserRepository;
import com.example.GeneralLedger.Service.Security.JWTService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UserService {
    private final JWTService jwtService;
    private final AuthenticationManager authManager;
    private final UserRepository userRepo;

    public UserService(JWTService jwtService, AuthenticationManager authManager ,UserRepository userRepo){
        this.jwtService = jwtService;
        this.authManager = authManager;
        this.userRepo = userRepo;
    }

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder(12);


    public Users createUser(Users user) {
        Optional<Users> existingUser = userRepo.findByUserName(user.getUserName());
        if (existingUser.isPresent()) {
            throw new RuntimeException("Username already exists!");
        }

        user.setPassword(passwordEncoder.encode(user.getPassword()));

        return userRepo.save(user);
    }
    public String login(String username, String password) {

        Authentication auth = authManager.authenticate(new UsernamePasswordAuthenticationToken(username,password));

        if(auth.isAuthenticated()){
            Users user = userRepo.findByUserName(username).orElseThrow(() -> new RuntimeException("User not found"));
            return jwtService.generateToken(user.getUserName(),user.getId(),user.getRole(),user.getCompany().getSchemaName(),user.getCompany().getId());
        }
        return "fail";
    }
}
