package com.peoplemanager.peopleapi.service;

import com.peoplemanager.peopleapi.entity.RefreshToken;
import com.peoplemanager.peopleapi.entity.User;
import com.peoplemanager.peopleapi.repository.RefreshTokenRepository;
import com.peoplemanager.peopleapi.repository.UserRepository;
import org.springframework.stereotype.Service;
import java.util.Date;
import java.util.UUID;

@Service
public class RefreshTokenService {

    private final RefreshTokenRepository repository;
    private final UserRepository userRepository;

    public RefreshTokenService(RefreshTokenRepository repository, UserRepository userRepository) {
        this.repository = repository;
        this.userRepository = userRepository;
    }

    public RefreshToken create(String username) {
        User user = userRepository.findByUsername(username).orElseThrow();

        RefreshToken token = new RefreshToken();
        token.setUser(user);
        token.setToken(UUID.randomUUID().toString());
        token.setExpiration(new Date(System.currentTimeMillis() + 1000L * 60 * 60 * 24 * 7));

        return repository.save(token);
    }

    public RefreshToken validate(String token) {
        RefreshToken refreshToken = repository.findByToken(token).orElseThrow(() -> new RuntimeException("Token inválido"));

        if (refreshToken.getExpiration().before(new Date())) {
            repository.delete(refreshToken);
            throw new RuntimeException("Token expirado");
        }

        return refreshToken;
    }
}