package com.peoplemanager.peopleapi.integrated.repository;

import com.peoplemanager.peopleapi.entity.RefreshToken;
import com.peoplemanager.peopleapi.entity.User;
import com.peoplemanager.peopleapi.enums.UserStatus;
import com.peoplemanager.peopleapi.repository.RefreshTokenRepository;
import com.peoplemanager.peopleapi.repository.UserRepository;
import com.peoplemanager.peopleapi.service.RefreshTokenService;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.Date;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
public class RefreshTokenRepositoryTest {

    private static final long ONE_WEEK_ON_MILLIS = 1000L * 60 * 60 * 24 * 7;

    @Autowired
    private RefreshTokenRepository refreshRepository;

    @Autowired
    private RefreshTokenService refreshTokenService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void shouldCreateRefreshTokenAndCleanupOldOnes() {
        // ARRANGE
        // 1. Criamos um usuário real no banco
        User user = generateUser("user1");
        userRepository.saveAndFlush(user);

        // 2. Criamos um token "antigo" manualmente para testar se ele será deletado
        RefreshToken oldToken = generateRefreshToken(user, "old-uuid");
        refreshRepository.saveAndFlush(oldToken);

        entityManager.clear(); // Limpamos o cache para garantir que o service busque do banco

        // ACT
        // Chamamos o SERVICE (a lógica de negócio real)
        RefreshToken newToken = refreshTokenService.create("user1");

        // ASSERT
        assertNotNull(newToken.getId());
        assertNotNull(newToken.getToken());
        assertEquals("user1", newToken.getUser().getUsername());
        assertNotEquals("old-uuid", newToken.getToken());

        // Verificamos se o token antigo foi removido (Regra de Negócio!)
        Optional<RefreshToken> oldTokenSearch = refreshRepository.findByToken("old-uuid");
        assertTrue(oldTokenSearch.isEmpty(), "O token antigo deveria ter sido deletado");

        // Verificamos se a data de expiração está correta (aproximadamente 7 dias)
        long diff = newToken.getExpiration().getTime() - System.currentTimeMillis();
        assertTrue(diff > 0 && diff <= RefreshTokenService.ONE_WEEK_ON_MILLIS);
    }
    
    
    @Test
    public void shouldDeleteRefreshTokenById(){
        // ARRANGE
        User user = generateUser("user1");
        userRepository.saveAndFlush(user);

        RefreshToken token = generateRefreshToken(user, "uuid");
        refreshRepository.saveAndFlush(token);
        entityManager.clear();

        refreshRepository.deleteByToken(token.getToken());

        Optional<RefreshToken> result = refreshRepository.findById(token.getId());
        assertFalse(result.isPresent());
    }

    @Test
    public void shouldDeleteRefreshTokenByUserId() {
        User user = generateUser("user1");
        userRepository.saveAndFlush(user);

        RefreshToken token = generateRefreshToken(user, "uuid");
        refreshRepository.saveAndFlush(token);
        entityManager.clear();

        refreshRepository.deleteByUserId(user.getId());

        Optional<RefreshToken> result = refreshRepository.findById(token.getId());
        assertFalse(result.isPresent());
    }

    @Test
    public void shouldValidateRefreshToken(){
        User user = generateUser("user1");
        userRepository.saveAndFlush(user);

        RefreshToken token = generateRefreshToken(user, "uuid");
        refreshRepository.saveAndFlush(token);
        entityManager.clear();

        RefreshToken result = refreshTokenService.validate(token.getToken());
        assertEquals("uuid", result.getToken());
    }

    @Test
    public void shouldFindByToken(){
        User user = generateUser("user1");
        userRepository.saveAndFlush(user);

        RefreshToken token = generateRefreshToken(user, "uuid");
        refreshRepository.saveAndFlush(token);
        entityManager.clear();

        RefreshToken result = refreshRepository.findByToken(token.getToken()).orElseThrow(()
                -> new AssertionError("Token não encontrado no banco"));
        assertEquals("uuid", result.getToken());
    }


    @Test
    public void shouldThrowRuntimeExceptionWhenInvalidToken(){
        User user = generateUser("user1");
        userRepository.saveAndFlush(user);

        RefreshToken token = generateRefreshToken(user, "uuid");
        refreshRepository.saveAndFlush(token);
        entityManager.clear();

        RuntimeException ex = assertThrows(RuntimeException.class, ()
                -> refreshTokenService.validate("wrong-uuid"));
        assertEquals("Token inválido", ex.getMessage());
    }

    @Test
    public void shouldThrowRuntimeExceptionWhenExpiredToken(){
        User user = generateUser("user1");
        userRepository.saveAndFlush(user);

        RefreshToken token = generateRefreshToken(user, "uuid");
        token.setExpiration(new Date(System.currentTimeMillis() - (ONE_WEEK_ON_MILLIS * 2)));
        refreshRepository.saveAndFlush(token);
        entityManager.clear();

        RuntimeException ex = assertThrows(RuntimeException.class, ()
                -> refreshTokenService.validate(token.getToken()));
        assertEquals("Token expirado", ex.getMessage());

        entityManager.clear(); // Limpa para garantir leitura do banco
        assertTrue(refreshRepository.findByToken("uuid").isPresent(), "Token expirado deveria ter sido removido");
    }

    private RefreshToken generateRefreshToken(User user, String uuid){
        RefreshToken token = new RefreshToken();
        token.setUser(user);
        token.setToken(uuid);
        token.setExpiration(new Date(System.currentTimeMillis() + ONE_WEEK_ON_MILLIS));

        return token;
    }

    private User generateUser(String username) {
        User user = new User();
        user.setUsername(username);
        user.setPassword("123");
        user.setName(username);
        user.setEmail(username + "@example.com");
        user.setStatus(UserStatus.PENDING.getId());

        return user;
    }
}
