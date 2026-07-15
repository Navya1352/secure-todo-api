package com.example.securetodo.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity 
public class SecurityConfig {

    @Autowired
    private CustomUserDetailsService userDetailsService;

    @Autowired
    private JwtAuthFilter jwtAuthFilter;

    // ---------- PASSWORD ENCODER  ----------
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
    // ---------- AUTHENTICATION PROVIDER ----------
    // This tells Spring HOW to check if a login attempt is valid:
    // "use CustomUserDetailsService to find the user, and this PasswordEncoder to check the password"
    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        
    DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService);
       
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }
    // ---------- AUTHENTICATION MANAGER ----------
    // This is the actual object that PERFORMS the login check when we call it
    // from our AuthController later (e.g. during POST /auth/login)
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
        @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // Disable CSRF protection — CSRF matters for browser cookie-based sessions,
            // but we're using stateless JWT tokens instead, so it doesn't apply here.
            .csrf(csrf -> csrf.disable())

            // Define which URLs need what level of access
            .authorizeHttpRequests(auth -> auth
                // Anyone can hit register/login WITHOUT a token — makes sense,
                // you can't have a token before you've even logged in!
                .requestMatchers("/auth/**").permitAll()

                // Only users with ROLE_ADMIN can hit anything under /admin/**
                .requestMatchers("/admin/**").hasRole("ADMIN")

                // Any other request just needs to be authenticated (any valid role)
                .anyRequest().authenticated()
            )

            // Tell Spring Security: "don't create or use HTTP sessions at all."
            // Every request must prove itself with a JWT 
            
            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS))

            // Register our authentication provider (the "how to check login" logic)
            .authenticationProvider(authenticationProvider())

            // THIS is where our JwtAuthFilter guard actually gets placed into the chain 
            // "run OUR filter BEFORE Spring's built-in username/password filter runs"
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}

    

