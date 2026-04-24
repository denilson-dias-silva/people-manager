package com.peoplemanager.peopleapi.service;

import com.peoplemanager.peopleapi.exception.RefreshTokenException;
import org.springframework.transaction.annotation.Transactional;
import com.peoplemanager.peopleapi.entity.RefreshToken;
import com.peoplemanager.peopleapi.entity.User;
import com.peoplemanager.peopleapi.repository.RefreshTokenRepository;
import com.peoplemanager.peopleapi.repository.UserRepository;
import org.springframework.stereotype.Service;
import java.util.Date;
import java.util.UUID;

@Service
public class RefreshTokenService {

    private final RefreshTokenRepository refreshRepository;
    private final UserRepository userRepository;
    public static final long ONE_WEEK_ON_MILLIS = 1000L * 60 * 60 * 24 * 7;


    public RefreshTokenService(RefreshTokenRepository repository, UserRepository userRepository) {
        this.refreshRepository = repository;
        this.userRepository = userRepository;
    }

    @Transactional
    public RefreshToken create(String username) {
        User user = userRepository.findByUsername(username).orElseThrow();

        refreshRepository.deleteByUserId(user.getId());

        RefreshToken token = new RefreshToken();
        token.setUser(user);
        token.setToken(UUID.randomUUID().toString());
        token.setExpiration(new Date(System.currentTimeMillis() + ONE_WEEK_ON_MILLIS));

        return refreshRepository.save(token);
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