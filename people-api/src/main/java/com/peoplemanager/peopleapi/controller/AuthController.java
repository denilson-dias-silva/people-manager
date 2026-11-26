package com.peoplemanager.peopleapi.controller;

import com.peoplemanager.peopleapi.dto.login.LoginRequestDTO;
import com.peoplemanager.peopleapi.dto.login.LoginResponseDTO;
import com.peoplemanager.peopleapi.dto.token.RefreshResponseDTO;
import com.peoplemanager.peopleapi.dto.user.UserResponseDTO;
import com.peoplemanager.peopleapi.entity.RefreshToken;
import com.peoplemanager.peopleapi.entity.User;
import com.peoplemanager.peopleapi.exception.RefreshTokenException;
import com.peoplemanager.peopleapi.service.CustomUserDetailsService;
import com.peoplemanager.peopleapi.service.JwtService;
import com.peoplemanager.peopleapi.service.RefreshTokenService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.http.ResponseCookie;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private static final String REFRESH_COOKIE_NAME = "refresh_token";
    private static final String REFRESH_COOKIE_PATH = "/auth";

    private final AuthenticationManager authenticationManager;
    private final CustomUserDetailsService customUserDetailsService;
    private final RefreshTokenService refreshTokenService;
    private final JwtService jwtService;
    private final boolean secureCookie;

    public AuthController(AuthenticationManager authenticationManager,
                          CustomUserDetailsService customUserDetailsService,
                          RefreshTokenService refreshTokenService,
                          JwtService jwtService,
                          @Value("${app.auth-cookie-secure:false}") boolean secureCookie) {
        this.authenticationManager = authenticationManager;
        this.customUserDetailsService = customUserDetailsService;
        this.refreshTokenService = refreshTokenService;
        this.jwtService = jwtService;
        this.secureCookie = secureCookie;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequestDTO dto) {

        var authToken = new UsernamePasswordAuthenticationToken(
                dto.getUsername(),
                dto.getPassword()
        );

        authenticationManager.authenticate(authToken);

        User user = customUserDetailsService.findUserByUsername(dto.getUsername());

        String accessToken = jwtService.generateToken(user);
        String refreshToken = refreshTokenService.create(user.getUsername()).getToken();

        UserResponseDTO userDto = new UserResponseDTO(user.getUsername(), user.getName(), user.getEmail());
        LoginResponseDTO response = new LoginResponseDTO(accessToken, userDto);

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, createRefreshCookie(refreshToken).toString())
                .body(response);
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(
            @CookieValue(name = REFRESH_COOKIE_NAME, required = false) String refreshToken) {
        if (refreshToken != null) {
            refreshTokenService.delete(refreshToken);
        }

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, clearRefreshCookie().toString())
                .body("Logout realizado com sucesso");
    }

    @PostMapping("/refresh")
    public ResponseEntity<RefreshResponseDTO> refresh(
            @CookieValue(name = REFRESH_COOKIE_NAME, required = false) String refreshToken) {
        if (refreshToken == null || refreshToken.isBlank()) {
                throw new RefreshTokenException("Token inválido");
        }
        RefreshToken token = refreshTokenService.validate(refreshToken);
        User user = token.getUser();

        String newAccessToken = jwtService.generateToken(user);

        UserResponseDTO userDto = new UserResponseDTO(user.getUsername(), user.getName(), user.getEmail());
        return ResponseEntity.ok(new RefreshResponseDTO(newAccessToken, userDto));
    }

    private ResponseCookie createRefreshCookie(String refreshToken) {
        return ResponseCookie.from(REFRESH_COOKIE_NAME, refreshToken)
                .httpOnly(true)
                .secure(secureCookie)
                .sameSite("Lax")
                .path(REFRESH_COOKIE_PATH)
                .build();
    }

    private ResponseCookie clearRefreshCookie() {
        return ResponseCookie.from(REFRESH_COOKIE_NAME, "")
                .httpOnly(true)
                .secure(secureCookie)
                .sameSite("Lax")
                .path(REFRESH_COOKIE_PATH)
                .maxAge(Duration.ZERO)
                .build();
    }

}