package com.bank.auth.service;

import com.bank.auth.dto.AuthRequest;
import com.bank.auth.dto.AuthResponse;
import com.bank.auth.entity.BankUser;
import com.bank.auth.repository.BankUserRepository;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.Map;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {

    private final BankUserRepository bankUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final SecretKey secretKey;
    private final long expirySeconds;

    public AuthService(
        BankUserRepository bankUserRepository,
        PasswordEncoder passwordEncoder,
        @Value("${security.jwt.secret}") String jwtSecret,
        @Value("${security.jwt.expiry-seconds}") long expirySeconds
    ) {
        this.bankUserRepository = bankUserRepository;
        this.passwordEncoder = passwordEncoder;
        this.secretKey = Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
        this.expirySeconds = expirySeconds;
    }

    public AuthResponse authenticate(AuthRequest request) {
        BankUser user = bankUserRepository.findByUsername(request.username())
            .filter(BankUser::isEnabled)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials"));

        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials");
        }

        Instant issuedAt = Instant.now();
        Instant expiresAt = issuedAt.plusSeconds(expirySeconds);

        String token = Jwts.builder()
            .subject(user.getUsername())
            .issuer("bank-auth-service")
            .issuedAt(Date.from(issuedAt))
            .expiration(Date.from(expiresAt))
            .claims(Map.of(
                "role", user.getRole(),
                "customerId", user.getCustomerId()
            ))
            .signWith(secretKey)
            .compact();

        return new AuthResponse(token, "Bearer", expirySeconds, user.getCustomerId(), user.getRole());
    }
}
