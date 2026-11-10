package com.peoplemanager.peopleapi.unit;

import com.peoplemanager.peopleapi.entity.User;
import com.peoplemanager.peopleapi.enums.UserStatus;
import com.peoplemanager.peopleapi.repository.UserRepository;
import com.peoplemanager.peopleapi.service.CustomUserDetailsService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomUserDetailsServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private CustomUserDetailsService service;

    @Test
    void shouldLoadUserByUsernameSuccessfully() {
        // ARRANGE
        User user = new User();
        user.setId(1L);
        user.setUsername("john");
        user.setPassword("encoded_password");
        user.setStatus(UserStatus.PENDING.getId());

        when(userRepository.findByUsername("john")).thenReturn(Optional.of(user));

        // ACT
        UserDetails result = service.loadUserByUsername("john");

        // ASSERT
        assertNotNull(result);
        assertEquals("john", result.getUsername());
        verify(userRepository).findByUsername("john");
    }

    @Test
    void shouldThrowExceptionWhenUserDoesNotExist() {
        // ARRANGE
        when(userRepository.findByUsername("nonexistent")).thenReturn(Optional.empty());

        // ACT & ASSERT
        assertThrows(UsernameNotFoundException.class, () -> {
            service.loadUserByUsername("nonexistent");
        });

        verify(userRepository).findByUsername("nonexistent");
    }

    @Test
    void shouldThrowExceptionWithCorrectMessageWhenUserNotFound() {
        // ARRANGE
        when(userRepository.findByUsername("ghost")).thenReturn(Optional.empty());

        // ACT & ASSERT
        UsernameNotFoundException exception = assertThrows(UsernameNotFoundException.class, () -> {
            service.loadUserByUsername("ghost");
        });

        assertTrue(exception.getMessage().contains("Usuário não encontrado"));
        verify(userRepository).findByUsername("ghost");
    }
}

