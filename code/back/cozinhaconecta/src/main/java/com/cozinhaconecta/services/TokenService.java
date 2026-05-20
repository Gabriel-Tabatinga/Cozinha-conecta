package com.cozinhaconecta.services;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.cozinhaconecta.models.User;
import com.cozinhaconecta.models.UserRole;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

@Service
public class TokenService {

    @Value("${api.security.token.secret}")
    private String secret;

    @Value("${api.security.token.issuer:cozinhaconecta}")
    private String issuer;

    @Value("${api.security.access.ttl.minutes:120}")
    private long accessTtlMinutes;

    @Value("${api.security.refresh.ttl.days:7}")
    private long refreshTtlDays;

    private Algorithm algorithm() {
        return Algorithm.HMAC256(secret);
    }

    // Converte as roles do usuário para um array de String
    // Em TokenService.java
    private String[] rolesOf(User user) {
        // Converte a Collection<GrantedAuthority> para um array de Strings
        return user.getAuthorities().stream()
                .map(auth -> auth.getAuthority())
                .toArray(String[]::new);
    }

    public String generateAccessToken(User user) {
        Instant now = Instant.now();
        return JWT.create()
                .withIssuer(issuer)
                .withSubject(user.getId().toString())
                .withIssuedAt(now)
                .withExpiresAt(now.plus(Duration.ofMinutes(accessTtlMinutes)))
                .withJWTId(UUID.randomUUID().toString())
                .withClaim("typ", "access")
                .withClaim("username", user.getUsername())
                .withArrayClaim("roles", rolesOf(user))
                .sign(algorithm());
    }

    public String generateRefreshToken(User user) {
        Instant now = Instant.now();
        return JWT.create()
                .withIssuer(issuer)
                .withSubject(user.getId().toString())
                .withIssuedAt(now)
                .withExpiresAt(now.plus(Duration.ofDays(refreshTtlDays)))
                .withJWTId(UUID.randomUUID().toString())
                .withClaim("typ", "refresh")
                .sign(algorithm());
    }

    public DecodedJWT verifyAccess(String token) {
        JWTVerifier verifier = JWT.require(algorithm())
                .withIssuer(issuer)
                .withClaim("typ", "access")
                .acceptLeeway(1)
                .build();
        return verifier.verify(token);
    }

    public DecodedJWT verifyRefresh(String token) {
        JWTVerifier verifier = JWT.require(algorithm())
                .withIssuer(issuer)
                .withClaim("typ", "refresh")
                .acceptLeeway(1)
                .build();
        return verifier.verify(token);
    }

    public String validateToken(String token) {
        try {
            return verifyAccess(token).getSubject();
        } catch (Exception e) {
            return null;
        }
    }
}
