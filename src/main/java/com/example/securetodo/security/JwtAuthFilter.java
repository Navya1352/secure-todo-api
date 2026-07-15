package com.example.securetodo.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;


import org.jspecify.annotations.NonNull;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
@Component
public class JwtAuthFilter extends OncePerRequestFilter {
    @Autowired
    private JwtService jwtService;

    @Autowired
    private CustomUserDetailsService userDetailsService;
    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException,  java.io.IOException {
  // Step 1: Look at the "Authorization" header on the incoming request.
        // A valid one looks like: "Authorization: Bearer eyJhbGciOiJIUzI1NiJ9..."
        final String authHeader = request.getHeader("Authorization");
        final String jwt;
        final String username;
        //Step 2: If there's no header, or it doesn't start with "Bearer ",
        // this request isn't even trying to authenticate with a JWT —
        // let it pass through to the next filter/checkpoint without doing anything.
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }
        // Step 3: Strip off the "Bearer " prefix (7 characters) to get just the raw token.
        jwt = authHeader.substring(7);

        // Step 4: Ask JwtService: who does this token claim to belong to?
        username = jwtService.extractUsername(jwt);
// Step 5: Only proceed if we found a username AND nobody is already
        // authenticated in this request yet (avoids redundant work).
        if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {

            // Step 6: Look up the real user details from the database
            
            UserDetails userDetails = userDetailsService.loadUserByUsername(username);
            // Step 7: Ask JwtService: is this token actually valid for this user
            // (correct username match, not expired)?
            if (jwtService.isTokenValid(jwt, userDetails)) {

                // Step 8: Build an "authentication token" object — this is Spring
                // Security's internal representation of "this request is authenticated."
                UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                        userDetails,
                        null, // no credentials needed here — we already proved identity via JWT
                        userDetails.getAuthorities() // their roles/permissions
                );
                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                // Step 9: Register this authentication in Spring Security's "context" —
                // this is the actual moment the request becomes "logged in" for
                // everything downstream (controllers, @PreAuthorize checks, etc.)
                SecurityContextHolder.getContext().setAuthentication(authToken);
            }
        }
        // Step 10: Whether we authenticated or not, let the request continue
        // to the next filter in the chain (eventually reaching the controller).
        filterChain.doFilter(request, response);
    }

}
