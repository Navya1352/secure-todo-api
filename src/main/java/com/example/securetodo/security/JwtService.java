package com.example.securetodo.security;

import javax.crypto.SecretKey;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import java.util.Date;
import java.util.function.Function;
@Service
public class JwtService {
    // This is the SECRET used to "sign" every token — like a wax seal only we know how to make.
    // Must be at least 32 characters for the HS256 algorithm we're using below.
    // NOTE: hardcoding this is temporary for learning — in a real app this comes from
    // an environment variable, same lesson as the database password.
    private static final String SECRET_KEY = "ThisIsASecretKeyForJwtSigningMustBe32CharsMin";

    private SecretKey getSigningKey() {
        // Converts our plain String secret into a proper cryptographic key object
        // that the JJWT library can use to sign/verify tokens.
        return Keys.hmacShaKeyFor(SECRET_KEY.getBytes());
    }
    // ---------- CREATING A TOKEN ----------
    public String generateToken(UserDetails userDetails) {
        return Jwts.builder()
                .setSubject(userDetails.getUsername())      // WHO this token belongs to
                .setIssuedAt(new Date(System.currentTimeMillis()))                  // WHEN it was created
                .setExpiration(new Date(System.currentTimeMillis() + 1000 * 60 * 60)) // WHEN it expires (+1 hour)
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)                // SEAL it with our secret
                .compact();                                                        // turn it into the final token string
    }
    // ---------- READING A TOKEN ----------
    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    public Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    private <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    private Claims extractAllClaims(String token) {
        // This line verifies the signature. If someone tampered with the token,
        // or it was signed with a different key, this throws an exception here.
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
    // ---------- VALIDATING A TOKEN ----------
    public boolean isTokenValid(String token, UserDetails userDetails) {
        final String username = extractUsername(token);
        return username.equals(userDetails.getUsername()) && !isTokenExpired(token);
    }

    private boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

}
