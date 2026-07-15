package com.example.securetodo.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.securetodo.dto.AuthResponse;
import com.example.securetodo.dto.LoginRequest;
import com.example.securetodo.dto.RegisterRequest;
import com.example.securetodo.model.Role;
import com.example.securetodo.model.User;
import com.example.securetodo.repository.UserRepository;
import com.example.securetodo.security.JwtService;
@Service
public class AuthService {
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private AuthenticationManager authenticationManager;
    public String promoteToAdmin(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        user.setRole(Role.ADMIN);
        userRepository.save(user);
        return username + " has been promoted to ADMIN";
    }
// ---------- REGISTER ----------
    public String register(RegisterRequest request) {

        // Step 1: check if the username is already taken
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("Username already exists");
        }

        // Step 2: build a new User object, but NEVER store the raw password —
        // always hash it first using our BCrypt PasswordEncoder
        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        // Step 3: default to USER role unless explicitly ADMIN is requested
        // (in a real production app, you'd likely NEVER trust a self-declared
        // ADMIN role from the request at all )
        user.setRole(Role.USER);

        // Step 4: save the new user to the database
        userRepository.save(user);

        return "User registered successfully!";
        
    }
        // ---------- LOGIN ----------
    public AuthResponse login(LoginRequest request) {

        // Step 1: this line actually PERFORMS the login check —
        // it internally uses our DaoAuthenticationProvider, which uses
        // CustomUserDetailsService (to find the user) and PasswordEncoder
        // (to check the password). If anything is wrong, this THROWS
        // an exception automatically — we don't need to write that check ourselves.
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsername(),
                        request.getPassword()
                )
        );
        
        // Step 2: if we reach this line, the login was successful.
        // Now look up the full UserDetails object so we can generate a token for them.
        UserDetails userDetails = userRepository.findByUsername(request.getUsername())
                .map(user -> org.springframework.security.core.userdetails.User.builder()
                        .username(user.getUsername())
                        .password(user.getPassword())
                        .authorities("ROLE_" + user.getRole().name())
                        .build())
                .orElseThrow(() -> new RuntimeException("User not found"));
                //Step 3: generate a JWT for this now-verified user
        String token = jwtService.generateToken(userDetails);

        // Step 4: wrap it in our AuthResponse DTO and return it
        return new AuthResponse(token);

    }
}
