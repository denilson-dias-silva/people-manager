package com.peoplemanager.peopleapi.controller;

import com.peoplemanager.peopleapi.dto.login.LoginRequestDTO;
import com.peoplemanager.peopleapi.dto.login.LoginResponseDTO;
import com.peoplemanager.peopleapi.dto.token.RefreshResponseDTO;
import com.peoplemanager.peopleapi.dto.user.UpdatePasswordRequestDTO;
import com.peoplemanager.peopleapi.dto.user.UserResponseDTO;
import com.peoplemanager.peopleapi.entity.RefreshToken;
import com.peoplemanager.peopleapi.entity.User;
import com.peoplemanager.peopleapi.exception.RefreshTokenException;
import com.peoplemanager.peopleapi.service.*;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.http.ResponseCookie;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;

@RestController
@RequestMapping("/auth")
public class AuthController {
    private static final String REFRESH_COOKIE_NAME = "refresh_token";
    private static final String REFRESH_COOKIE_PATH = "/auth";

    private final AuthenticationManager authenticationManager;
    private final CustomUserDetailsService customUserDetailsService;
    private final AuthTokenService authTokenService;
    private final ResetPasswordService resetPasswordService;
    private final JwtService jwtService;
    private final boolean secureCookie;


    public AuthController(AuthenticationManager authenticationManager,
                          CustomUserDetailsService customUserDetailsService,
                          AuthTokenService authTokenService,
                          ResetPasswordService resetPasswordService,
                          JwtService jwtService,
                          @Value("${app.auth-cookie-secure:false}") boolean secureCookie) {
        this.authenticationManager = authenticationManager;
        this.customUserDetailsService = customUserDetailsService;
        this.authTokenService = authTokenService;
        this.resetPasswordService = resetPasswordService;
        this.jwtService = jwtService;
        this.secureCookie = secureCookie;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequestDTO dto) {

        // Cria um objeto que representa a tentativa de autenticação com o username e a senha informados.
        // Usa o username recebido no corpo da requisição como principal da autenticação.
        // Usa a senha recebida no corpo da requisição como credencial da autenticação.
        var authToken = new UsernamePasswordAuthenticationToken(
                dto.getUsername(),
                dto.getPassword()
        );

        // Solicita ao Spring Security que valide o username e a senha informados.
        authenticationManager.authenticate(authToken);

        User user = customUserDetailsService.findUserByUsername(dto.getUsername());

        // Gera o token JWT de acesso com as informações do usuário autenticado.
        String accessToken = jwtService.generateToken(user);
        // Cria e persiste um refresh token vinculado ao username do usuário.
        String refreshToken = authTokenService.create(user.getUsername(), AuthTokenService.ONE_WEEK_ON_MILLIS).getToken();

        UserResponseDTO userDto = new UserResponseDTO(user.getUsername(), user.getName(), user.getEmail());
        // Agrupa o access token e os dados do usuário na resposta de login.
        LoginResponseDTO response = new LoginResponseDTO(accessToken, userDto);

        // Retorna uma resposta HTTP 200 com os dados do usuário e o refresh token em um cookie.
        return ResponseEntity.ok()
                // Adiciona o refresh token ao cabeçalho Set-Cookie da resposta.
                .header(HttpHeaders.SET_COOKIE, createRefreshCookie(refreshToken).toString())
                // Define o corpo da resposta com o LoginResponseDTO.
                .body(response);
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(
            @CookieValue(name = REFRESH_COOKIE_NAME, required = false) String refreshToken) {
        if (refreshToken != null) {
            authTokenService.delete(refreshToken);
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
        RefreshToken token = authTokenService.validate(refreshToken);
        User user = token.getUser();

        String newAccessToken = jwtService.generateToken(user);

        UserResponseDTO userDto = new UserResponseDTO(user.getUsername(), user.getName(), user.getEmail());
        return ResponseEntity.ok(new RefreshResponseDTO(newAccessToken, userDto));
    }

    @GetMapping("/reset-password/{username}")
    public ResponseEntity<?> resetPassword(@PathVariable String username) {

        resetPasswordService.resetPassword(username);
        return ResponseEntity.ok("Password reset email sent");
    }

    @PutMapping("/update-password/{token}")
    public ResponseEntity<?> updatePassword(@PathVariable String token, @RequestBody @Valid UpdatePasswordRequestDTO requestDTO) {

        resetPasswordService.updatePassword(token, requestDTO.getPassword());
        return ResponseEntity.ok("Password updated successfully");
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