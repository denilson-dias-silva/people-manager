package com.peoplemanager.peopleapi.service;

import com.peoplemanager.peopleapi.config.JwtProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.*;

@Service
public class JwtService {

    private final JwtProperties properties;
    public static final long FIFTEEN_MINUTES_ON_MILLIS = 15 * 60 * 1000L;

    // ✅ CONSTRUTOR OBRIGATÓRIO (injeção de dependência)
    public JwtService(JwtProperties properties) {
        this.properties = properties;
    }

    public String generateToken(UserDetails userDetails) {
        return this.generateToken(userDetails, null);
    }

    // 🔐 GERA TOKEN
    public String generateToken(UserDetails userDetails, String machineId) {

        Map<String, Object> claims = new HashMap<>();

        //claims.put("machineId", machineId); // Identificador da máquina/browser

        claims.put("roles", userDetails.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .filter(auth -> auth.startsWith("ROLE_"))
                .toList());

        claims.put("permissions", userDetails.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .filter(auth -> !auth.startsWith("ROLE_"))
                .toList());

        return Jwts.builder()
                .claims(claims)
                .subject(userDetails.getUsername())
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + FIFTEEN_MINUTES_ON_MILLIS))
                .signWith(getSignKey())
                .compact();
    }

    // 🔍 EXTRAI USERNAME
    public String extractUsername(String token) {
        return extractAllClaims(token).getSubject();
    }

    // ✅ VALIDA TOKEN
    public boolean isTokenValid(String token, UserDetails userDetails) {
        final String username = extractUsername(token);
        return username.equals(userDetails.getUsername()) && !isTokenExpired(token);
    }

    public List<String> extractRoles(String token) {
        Claims claims = extractAllClaims(token);
        List<?> roles = claims.get("roles", List.class);

        return roles.stream()
                .map(Object::toString)
                .toList();
    }

    public List<String> extractPermissions(String token) {
        Claims claims = extractAllClaims(token);
        List<?> permissions = claims.get("permissions", List.class);

        if (permissions == null) return List.of();

        return permissions.stream()
                .map(Object::toString)
                .toList();
    }

    // =========================
    // MÉTODOS INTERNOS
    // =========================

    private boolean isTokenExpired(String token) {
        return extractAllClaims(token)
                .getExpiration()
                .before(new Date());
    }

    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(getSignKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    private SecretKey getSignKey() {
        byte[] keyBytes = Decoders.BASE64.decode(properties.getSecret());
        return Keys.hmacShaKeyFor(keyBytes);
    }
}