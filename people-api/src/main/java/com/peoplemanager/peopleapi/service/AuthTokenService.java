package com.peoplemanager.peopleapi.service;

import com.peoplemanager.peopleapi.exception.RefreshTokenException;
import org.springframework.transaction.annotation.Transactional;
import com.peoplemanager.peopleapi.entity.RefreshToken;
import com.peoplemanager.peopleapi.entity.User;
import com.peoplemanager.peopleapi.repository.RefreshTokenRepository;
import com.peoplemanager.peopleapi.repository.UserRepository;
import org.springframework.stereotype.Service;
import java.util.Date;
import java.security.SecureRandom;
import java.util.UUID;

@Service
public class AuthTokenService {

    private final RefreshTokenRepository refreshRepository;
    private final UserRepository userRepository;
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    private static final int MAX_TOKEN_LENGTH = 255;
    public static final long ONE_WEEK_ON_MILLIS = 1000L * 60 * 60 * 24 * 7;
    public static final long FIFTEEN_MINUTES_ON_MILLIS = 1000L * 60 * 15;


    public AuthTokenService(RefreshTokenRepository repository, UserRepository userRepository) {
        this.refreshRepository = repository;
        this.userRepository = userRepository;
    }

    @Transactional
    public RefreshToken create(String username, Long timeToExpireMillis) {
        return create(username, timeToExpireMillis, null);
    }

    @Transactional
    public RefreshToken create(String username, Long timeToExpireMillis, Integer tokenLength) {
        if (tokenLength != null && (tokenLength < 1 || tokenLength > MAX_TOKEN_LENGTH)) {
            throw new IllegalArgumentException("Token length must be between 1 and " + MAX_TOKEN_LENGTH);
        }

        User user = userRepository.findByUsername(username).orElseThrow();

        refreshRepository.deleteByUserId(user.getId());

        RefreshToken token = new RefreshToken();
        token.setUser(user);
        token.setToken(tokenLength == null ? UUID.randomUUID().toString() : generateNumericToken(tokenLength));
        token.setExpiration(new Date(System.currentTimeMillis() + timeToExpireMillis));

        return refreshRepository.save(token);
    }

    private String generateNumericToken(int length) {
        StringBuilder token = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            token.append(SECURE_RANDOM.nextInt(10));
        }
        return token.toString();
    }

    @Transactional
    public void delete(String token) {
        refreshRepository.deleteByToken(token);
    }

    public RefreshToken validate(String token) {
        RefreshToken refreshToken = refreshRepository.findByToken(token).orElseThrow(() -> new RefreshTokenException("Token inválido"));

        if (refreshToken.getExpiration().before(new Date())) {
            refreshRepository.delete(refreshToken);
            throw new RefreshTokenException("Token expirado");
        }

        return refreshToken;
    }

}