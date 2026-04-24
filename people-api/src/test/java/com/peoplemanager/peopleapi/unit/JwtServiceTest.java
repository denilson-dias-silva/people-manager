package com.peoplemanager.peopleapi.unit;

import com.peoplemanager.peopleapi.config.JwtProperties;
import com.peoplemanager.peopleapi.service.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JwtServiceTest {

    @Mock
    private JwtProperties jwtProperties;

    private JwtService jwtService;

    @BeforeEach
    void setUp() {
        // Secret key para testes (base64 encoded)
        when(jwtProperties.getSecret()).thenReturn("TXlTdXBlclNlY3JldEtleUZvclRlc3RpbmdQdXJwb3Nlc1RoaXNJc0Eyc1RyaW5n");
        jwtService = new JwtService(jwtProperties);
    }

    @Test
    void shouldGenerateValidTokenForUser() {
        // ARRANGE
        Collection<GrantedAuthority> authorities = new ArrayList<>();
        authorities.add(new SimpleGrantedAuthority("ROLE_USER"));
        authorities.add(new SimpleGrantedAuthority("READ_PERSON"));

        UserDetails userDetails = new User("john", "password", authorities);

        // ACT
        String token = jwtService.generateToken(userDetails);

        // ASSERT
        assertNotNull(token);
        assertFalse(token.isEmpty());
        assertTrue(token.contains("."));
    }

    @Test
    void shouldExtractUsernameFromToken() {
        // ARRANGE
        Collection<GrantedAuthority> authorities = new ArrayList<>();
        authorities.add(new SimpleGrantedAuthority("ROLE_USER"));

        UserDetails userDetails = new User("john", "password", authorities);
        String token = jwtService.generateToken(userDetails);

        // ACT
        String extractedUsername = jwtService.extractUsername(token);

        // ASSERT
        assertEquals("john", extractedUsername);
    }

    @Test
    void shouldValidateTokenCorrectly() {
        // ARRANGE
        Collection<GrantedAuthority> authorities = new ArrayList<>();
        authorities.add(new SimpleGrantedAuthority("ROLE_USER"));

        UserDetails userDetails = new User("john", "password", authorities);
        String token = jwtService.generateToken(userDetails);

        // ACT
        boolean isValid = jwtService.isTokenValid(token, userDetails);

        // ASSERT
        assertTrue(isValid);
    }

    @Test
    void shouldReturnFalseForInvalidUsername() {
        // ARRANGE
        Collection<GrantedAuthority> authorities = new ArrayList<>();
        authorities.add(new SimpleGrantedAuthority("ROLE_USER"));

        UserDetails userDetails = new User("john", "password", authorities);
        UserDetails differentUser = new User("jane", "password", authorities);
        String token = jwtService.generateToken(userDetails);

        // ACT
        boolean isValid = jwtService.isTokenValid(token, differentUser);

        // ASSERT
        assertFalse(isValid);
    }

    @Test
    void shouldExtractRolesFromToken() {
        // ARRANGE
        Collection<GrantedAuthority> authorities = new ArrayList<>();
        authorities.add(new SimpleGrantedAuthority("ROLE_ADMIN"));
        authorities.add(new SimpleGrantedAuthority("ROLE_USER"));
        authorities.add(new SimpleGrantedAuthority("READ_PERSON"));

        UserDetails userDetails = new User("john", "password", authorities);
        String token = jwtService.generateToken(userDetails);

        // ACT
        List<String> roles = jwtService.extractRoles(token);

        // ASSERT
        assertNotNull(roles);
        assertEquals(2, roles.size());
        assertTrue(roles.contains("ROLE_ADMIN"));
        assertTrue(roles.contains("ROLE_USER"));
    }

    @Test
    void shouldExtractPermissionsFromToken() {
        // ARRANGE
        Collection<GrantedAuthority> authorities = new ArrayList<>();
        authorities.add(new SimpleGrantedAuthority("ROLE_USER"));
        authorities.add(new SimpleGrantedAuthority("READ_PERSON"));
        authorities.add(new SimpleGrantedAuthority("CREATE_PERSON"));

        UserDetails userDetails = new User("john", "password", authorities);
        String token = jwtService.generateToken(userDetails);

        // ACT
        List<String> permissions = jwtService.extractPermissions(token);

        // ASSERT
        assertNotNull(permissions);
        assertEquals(2, permissions.size());
        assertTrue(permissions.contains("READ_PERSON"));
        assertTrue(permissions.contains("CREATE_PERSON"));
    }
}

