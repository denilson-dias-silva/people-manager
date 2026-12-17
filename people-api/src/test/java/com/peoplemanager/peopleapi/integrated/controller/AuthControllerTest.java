package com.peoplemanager.peopleapi.integrated.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.peoplemanager.peopleapi.dto.login.LoginRequestDTO;
import com.peoplemanager.peopleapi.entity.Permission;
import com.peoplemanager.peopleapi.entity.Role;
import com.peoplemanager.peopleapi.entity.User;
import com.peoplemanager.peopleapi.enums.UserStatus;
import com.peoplemanager.peopleapi.repository.RefreshTokenRepository;
import com.peoplemanager.peopleapi.repository.UserRepository;
import com.peoplemanager.peopleapi.service.JwtService;
import com.peoplemanager.peopleapi.service.AuthTokenService;
import com.peoplemanager.peopleapi.util.TestUtil;
import jakarta.transaction.Transactional;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UserDetailsService userDetailsService;

    @Autowired
    private AuthTokenService authTokenService;

    @Autowired
    private RefreshTokenRepository refreshTokenRepository;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private ObjectMapper objectMapper;

    //Login
    @Test
    void shouldAuthenticateUserAndReturnTokensWhenCredentialsAreValid() throws Exception {
        User user = TestUtil.ganerateUser(null, "john", passwordEncoder.encode("123"));
        user.setStatus(UserStatus.ACTIVE.getId());
        userRepository.save(user);

        LoginRequestDTO dto = TestUtil.ganerateLoginRequestDTO("john","123");

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").exists())
                .andExpect(jsonPath("$.refreshToken").doesNotExist())
                .andExpect(header().string("Set-Cookie",
                        org.hamcrest.Matchers.allOf(
                                org.hamcrest.Matchers.containsString("refresh_token="),
                                org.hamcrest.Matchers.containsString("HttpOnly"),
                                org.hamcrest.Matchers.containsString("SameSite=Lax"),
                                org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString("Max-Age"))
                        )));
    }

    @Test
    void shouldReturn401WhenPasswordIsIncorrect() throws Exception {
        // 1. Prepara o usuário com a senha correta "123"
        User user = TestUtil.ganerateUser(null, "john", passwordEncoder.encode("123"));
        userRepository.save(user);

        // 2. Tenta logar com "senha_errada"
        LoginRequestDTO dto = TestUtil.ganerateLoginRequestDTO("john", "senha-errada");

        // 3. Valida se o status retornado é 401 (Unauthorized)
        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isUnauthorized()); // 👈 Valida o 401
    }

    @Test
    //@WithMockUser(username = "admin", authorities = {"READ_PERSON", "CREATE_PERSON", "UPDATE_PERSON", "DELETE_PERSON"})
    void shouldReturn401WhenUserDoesNotExist()  throws Exception {
        // 1. Prepara o usuário com a senha correta "123"
        User user = TestUtil.ganerateUser(null, "john", passwordEncoder.encode("123"));
        userRepository.save(user);

        // 2. Tenta logar com "senha_errada"
        LoginRequestDTO dto = TestUtil.ganerateLoginRequestDTO("john1", "123");

        // 3. Valida se o status retornado é 401 (Unauthorized)
        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isUnauthorized()); // 👈 Valida o 401
    }


    //refresh
    @Test
    void shouldGenerateNewAccessTokenWhenRefreshTokenIsValid() throws Exception {
        Permission readPermission = TestUtil.ganeratePermission(null, "READ_USER");
        Role role = TestUtil.ganerateRole(null, "ROLE_ADMIN", readPermission);
        User user = TestUtil.ganerateUser(null, "john", passwordEncoder.encode("123"), role);
        userRepository.save(user);

        String refreshToken = authTokenService.create("john", AuthTokenService.ONE_WEEK_ON_MILLIS).getToken();

        mockMvc.perform(post("/auth/refresh")
                        .cookie(new Cookie("refresh_token", refreshToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").exists())
                .andExpect(jsonPath("$.user.username", is("john")))
                .andExpect(result -> {
                    String accessToken = objectMapper.readTree(result.getResponse().getContentAsString())
                            .get("accessToken").asText();
                    org.junit.jupiter.api.Assertions.assertTrue(
                            jwtService.extractPermissions(accessToken).contains("READ_USER")
                    );
                });
    }

    @Test
    void shouldReturn403WhenRefreshTokenIsExpiredOrInvalid()  throws Exception {
        // 3. Execução e Validação
        mockMvc.perform(post("/auth/refresh")
                        .cookie(new Cookie("refresh_token", "token_invalido")))
                .andExpect(status().isForbidden());
    }

    //logout
    @Test
    void shouldDeleteRefreshTokenAndReturnOk() throws Exception {
        // 1. Setup - Criando cenário real
        // Deixamos o ID por conta do banco e passamos a senha para o encoder
        User user = TestUtil.ganerateUser(null, "john", passwordEncoder.encode("123"));
        userRepository.save(user);

        // Criamos o refresh token para o usuário
        String refreshTokenStr = authTokenService.create("john", AuthTokenService.ONE_WEEK_ON_MILLIS).getToken();

        // Verificamos se ele REALMENTE existe antes de começar
        assertTrue(refreshTokenRepository.findByToken(refreshTokenStr).isPresent());

        // 2. Execução
        mockMvc.perform(post("/auth/logout")
                        .cookie(new Cookie("refresh_token", refreshTokenStr)))
                .andExpect(status().isOk())
                .andExpect(header().string("Set-Cookie",
                        org.hamcrest.Matchers.allOf(
                                org.hamcrest.Matchers.containsString("refresh_token="),
                                org.hamcrest.Matchers.containsString("Max-Age=0")
                        )));

        // 3. A "Morte Súbita" (A validação mais importante)
        // O teste só é completo se garantirmos que o token sumiu do mapa
        boolean aindaExiste = refreshTokenRepository.findByToken(refreshTokenStr).isPresent();
        assertFalse(aindaExiste, "O Refresh Token deveria ter sido removido do banco de dados");
    }

    @Test
    void shouldAccessProtectedEndpointWithValidToken() throws Exception {
        Permission readPermission = TestUtil.ganeratePermission(null,"READ_PERSON");
        Role role = TestUtil.ganerateRole(1L, "ROLE_ADMIN", readPermission);
        User user = TestUtil.ganerateUser(null, "john", passwordEncoder.encode("123"), role);
        userRepository.save(user);

        // 4. Gera o token e chama o endpoint
        UserDetails userDetails = userDetailsService.loadUserByUsername("john");
        String token = jwtService.generateToken(userDetails);

        mockMvc.perform(get("/person")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
    }

    @Test
    void shouldReturn403WhenAccessingProtectedEndpointWithoutToken() throws Exception {
        mockMvc.perform(get("/person"))
                .andExpect(status().isForbidden());
    }
}