package com.peoplemanager.peopleapi.integrated.service;

import com.peoplemanager.peopleapi.entity.RefreshToken;
import com.peoplemanager.peopleapi.entity.User;
import com.peoplemanager.peopleapi.repository.RefreshTokenRepository;
import com.peoplemanager.peopleapi.repository.UserRepository;
import com.peoplemanager.peopleapi.service.AuthTokenService;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
public class AuthTokenServiceTest {

    @Autowired
    private AuthTokenService authTokenService;

    @Autowired
    private RefreshTokenRepository refreshRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    @DisplayName("Deve criar um novo token e remover tokens antigos do mesmo usuário")
    void shouldCreateRefreshTokenAndCleanupOldOnes() {
        // ARRANGE
        // Usa o usuário "user01" criado pela migration V1.
        String username = "user01";
        User user = userRepository.findByUsername(username).orElseThrow();

        // Criamos um token manual "sujo" para garantir que o service vai limpá-lo
        RefreshToken oldToken = new RefreshToken();
        oldToken.setUser(user);
        oldToken.setToken("token-velho-123");
        oldToken.setExpiration(new Date(System.currentTimeMillis() + 100000));
        refreshRepository.saveAndFlush(oldToken);

        entityManager.clear();

        // ACT
        RefreshToken newToken = authTokenService.create(username, AuthTokenService.ONE_WEEK_ON_MILLIS);

        // ASSERT
        assertNotNull(newToken.getId());
        assertNotEquals("token-velho-123", newToken.getToken());
        assertEquals(username, newToken.getUser().getUsername());

        // Verificação da Regra de Negócio: O token antigo foi deletado?
        Optional<RefreshToken> searchOld = refreshRepository.findByToken("token-velho-123");
        assertTrue(searchOld.isEmpty(), "O token antigo deveria ter sido removido pelo Service");

        // Verificação da expiração (aproximadamente 7 dias no futuro)
        long seteDiasEmMillis = 1000L * 60 * 60 * 24 * 7;
        long diff = newToken.getExpiration().getTime() - System.currentTimeMillis();
        assertTrue(diff > 0 && diff <= seteDiasEmMillis);
    }

    @Test
    @DisplayName("Deve validar um token com sucesso se ele não estiver expirado")
    void shouldValidateTokenSuccessfully() {
        // ARRANGE
        String username = "user02"; // Criado pela migration V1.
        RefreshToken token = authTokenService.create(username, AuthTokenService.ONE_WEEK_ON_MILLIS);
        entityManager.flush();
        entityManager.clear();

        // ACT
        RefreshToken result = authTokenService.validate(token.getToken());

        // ASSERT
        assertNotNull(result);
        assertEquals(token.getToken(), result.getToken());
    }

    @Test
    @DisplayName("Deve lançar exceção e remover o token se ele estiver expirado")
    void shouldThrowExceptionAndRemoveTokenWhenExpired() {
        // ARRANGE
        User user = userRepository.findByUsername("user01").orElseThrow();

        RefreshToken expiredToken = new RefreshToken();
        expiredToken.setUser(user);
        expiredToken.setToken("expired-uuid");
        // Definimos a expiração para 1 hora atrás
        expiredToken.setExpiration(new Date(System.currentTimeMillis() - 3600000));
        refreshRepository.saveAndFlush(expiredToken);

        entityManager.clear();

        // ACT & ASSERT
        RuntimeException ex = assertThrows(RuntimeException.class, () ->
                authTokenService.validate("expired-uuid")
        );

        assertEquals("Token expirado", ex.getMessage());

        // Verificação física: O service deve ter deletado o token do banco ao notar que expirou
        entityManager.flush();
        Optional<RefreshToken> dbToken = refreshRepository.findByToken("expired-uuid");
        assertTrue(dbToken.isEmpty(), "O token expirado deveria ter sido removido do banco");
    }

    @Test
    @DisplayName("Deve lançar exceção para token inexistente")
    void shouldThrowExceptionWhenTokenNotFound() {
        // ACT & ASSERT
        RuntimeException ex = assertThrows(RuntimeException.class, () ->
                authTokenService.validate("token-que-nao-existe")
        );
        assertEquals("Token inválido", ex.getMessage());
    }

    @Test
    @DisplayName("Deve deletar token pelo valor da String")
    void shouldDeleteTokenByString() {
        // ARRANGE
        RefreshToken token = authTokenService.create("user01", AuthTokenService.ONE_WEEK_ON_MILLIS);
        String tokenStr = token.getToken();

        // ACT
        authTokenService.delete(tokenStr);
        entityManager.flush();
        entityManager.clear();

        // ASSERT
        assertTrue(refreshRepository.findByToken(tokenStr).isEmpty());
    }
}