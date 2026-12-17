package com.peoplemanager.peopleapi.unit;

import com.peoplemanager.peopleapi.entity.RefreshToken;
import com.peoplemanager.peopleapi.entity.User;
import com.peoplemanager.peopleapi.repository.RefreshTokenRepository;
import com.peoplemanager.peopleapi.repository.UserRepository;
import com.peoplemanager.peopleapi.service.AuthTokenService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Date;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthTokenServiceTest {

    @Mock
    private RefreshTokenRepository refreshRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private AuthTokenService service;

    @Test
    void shouldCreateRefreshTokenSuccessfully() {
        // Arrange
        String username = "user1";
        User user = new User();
        user.setId(10L);
        user.setUsername(username);

        RefreshToken savedToken = new RefreshToken();
        savedToken.setId(1L);
        savedToken.setUser(user);

        when(userRepository.findByUsername(username)).thenReturn(Optional.of(user));
        // O deleteByUserId é void, não precisamos de 'when'
        when(refreshRepository.save(any(RefreshToken.class))).thenReturn(savedToken);

        // Act
        RefreshToken result = service.create(username, AuthTokenService.ONE_WEEK_ON_MILLIS);

        // Assert
        assertNotNull(result);
        verify(refreshRepository).deleteByUserId(10L); // Garante que limpou os antigos
        verify(refreshRepository).save(any(RefreshToken.class)); // Garante que salvou o novo
        
        // Dica: Usar ArgumentCaptor para validar o tempo de expiração gerado
        ArgumentCaptor<RefreshToken> captor = ArgumentCaptor.forClass(RefreshToken.class);
        verify(refreshRepository).save(captor.capture());
        assertNotNull(captor.getValue().getToken()); // Verifica se o UUID foi gerado
        assertTrue(captor.getValue().getToken().matches(
                "[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}"
        ));
    }

    @Test
    void shouldCreateNumericTokenWithRequestedLength() {
        String username = "user1";
        User user = new User();
        user.setId(10L);
        user.setUsername(username);

        when(userRepository.findByUsername(username)).thenReturn(Optional.of(user));
        when(refreshRepository.save(any(RefreshToken.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        RefreshToken result = service.create(username, AuthTokenService.FIFTEEN_MINUTES_ON_MILLIS, 6);

        assertTrue(result.getToken().matches("\\d{6}"));
    }

    @Test
    void shouldRejectInvalidNumericTokenLength() {
        assertThrows(IllegalArgumentException.class,
                () -> service.create("user1", AuthTokenService.FIFTEEN_MINUTES_ON_MILLIS, 0));
    }

    @Test
    void shouldDeleteTokenSuccessfully() {
        // Act
        service.delete("any-token");

        // Assert
        verify(refreshRepository).deleteByToken("any-token");
    }

    @Test
    void shouldValidateTokenSuccessfully() {
        // Arrange
        String tokenStr = "valid-uuid";
        RefreshToken token = new RefreshToken();
        token.setToken(tokenStr);
        // Expiração no futuro (daqui a 1 hora)
        token.setExpiration(new Date(System.currentTimeMillis() + 3600000));

        when(refreshRepository.findByToken(tokenStr)).thenReturn(Optional.of(token));

        // Act
        RefreshToken result = service.validate(tokenStr);

        // Assert
        assertEquals(tokenStr, result.getToken());
        verify(refreshRepository, never()).delete(any());
    }

    @Test
    void shouldThrowExceptionAndByDeleteWhenTokenIsExpired() {
        // Arrange
        String tokenStr = "expired-uuid";
        RefreshToken token = new RefreshToken();
        token.setToken(tokenStr);
        // Expiração no passado (1 hora atrás)
        token.setExpiration(new Date(System.currentTimeMillis() - 3600000));

        when(refreshRepository.findByToken(tokenStr)).thenReturn(Optional.of(token));

        // Act & Assert
        RuntimeException ex = assertThrows(RuntimeException.class, () -> service.validate(tokenStr));
        assertEquals("Token expirado", ex.getMessage());

        // Verificação crucial: o service deve deletar o token se estiver expirado
        verify(refreshRepository).delete(token);
    }

    @Test
    void shouldThrowExceptionWhenTokenNotFound() {
        // Arrange
        String tokenStr = "unknown-uuid";
        when(refreshRepository.findByToken(tokenStr)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(RuntimeException.class, () -> service.validate(tokenStr));
    }
}