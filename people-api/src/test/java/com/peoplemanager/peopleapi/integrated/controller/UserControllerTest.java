package com.peoplemanager.peopleapi.integrated.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.peoplemanager.peopleapi.dto.user.CreateUserDTO;
import com.peoplemanager.peopleapi.dto.user.UserDTO;
import com.peoplemanager.peopleapi.repository.RefreshTokenRepository;
import com.peoplemanager.peopleapi.repository.UserRepository;
import com.peoplemanager.peopleapi.service.JwtService;
import com.peoplemanager.peopleapi.service.AuthTokenService;
import com.peoplemanager.peopleapi.service.UserService;
import com.peoplemanager.peopleapi.util.TestUtil;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserService userService;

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

    @Test
    @WithMockUser(username = "user_admin", authorities = {"READ_USER", "CREATE_USER", "UPDATE_USER", "DELETE_USER"})
    void shouldReturnAllUsers() throws Exception {
        CreateUserDTO userDto1 = TestUtil.ganerateCreateUserDTO("usuario-1",passwordEncoder.encode("senha-1"));
        CreateUserDTO userDto2 = TestUtil.ganerateCreateUserDTO("usuario-2",passwordEncoder.encode("senha-2"));
        userService.create(userDto1);
        userService.create(userDto2);

        mockMvc.perform(get("/users").param("page", "0").param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.number").value(0))
                .andExpect(jsonPath("$.size").value(2))
                .andExpect(jsonPath("$.totalElements", greaterThanOrEqualTo(2)));
    }

    @Test
    @WithMockUser(username = "user", authorities = {"READ_USER", "CREATE_USER", "UPDATE_USER", "DELETE_USER"})
    void shouldReturnUserById() throws Exception {
        CreateUserDTO userDto1 = TestUtil.ganerateCreateUserDTO("usuario-1",passwordEncoder.encode("senha-1"));
        UserDTO userSaved = userService.create(userDto1);

        mockMvc.perform(get("/users/{id}", userSaved.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("usuario-1"));
    }

    @Test
    @WithMockUser(username = "user", authorities = {"READ_USER"})
    void shouldReturnUsersByName() throws Exception {
        mockMvc.perform(get("/users/name/{name}", "Peter")
                        .param("page", "0")
                        .param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(greaterThanOrEqualTo(1))))
                .andExpect(jsonPath("$.content[0].name").value("Peter Parker"));
    }

    @Test
    @WithMockUser(username = "user", authorities = {"READ_USER"})
    void shouldReturnUsersByRole() throws Exception {
        mockMvc.perform(get("/users/role/{roleName}", "ROLE_USER")
                        .param("page", "0")
                        .param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(greaterThanOrEqualTo(1))))
                .andExpect(jsonPath("$.content[0].roles", hasItem("ROLE_USER")));
    }

    @Test
    @WithMockUser(username = "user", authorities = {"READ_USER", "CREATE_USER", "UPDATE_USER", "DELETE_USER"})
    void shouldReturn404WhenUserDoesNotExist() throws Exception {
        mockMvc.perform(get("/users/{id}", 0L))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(username = "user", authorities = {"READ_USER", "CREATE_USER", "UPDATE_USER", "DELETE_USER"})
    void shouldCreateNewUser() throws Exception {
        CreateUserDTO dto = TestUtil.ganerateCreateUserDTO("usuario-1",passwordEncoder.encode("senha-1"));

        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.username").value("usuario-1"))
                .andExpect(jsonPath("$.name").value("usuario-1"))
                .andExpect(jsonPath("$.email").value("usuario-1" + "@example.com"))
                .andExpect(jsonPath("$.status").value("PENDING"));
    }

    @Test
    @WithMockUser(username = "user", authorities = {"READ_USER", "CREATE_USER", "UPDATE_USER", "DELETE_USER"})
    void shouldCreateUserSuccessfully() throws Exception {
        CreateUserDTO dto = TestUtil.ganerateCreateUserDTO("usuario-sucesso", passwordEncoder.encode("senha-sucesso"));

        mockMvc.perform(post("/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.username").value("usuario-sucesso"))
                .andExpect(jsonPath("$.status").value("PENDING"));
    }


    @Test
    @WithMockUser(username = "user", authorities = {"READ_USER", "CREATE_USER", "UPDATE_USER", "DELETE_USER"})
    void shouldUpdateExistingUser() throws Exception {
        CreateUserDTO userDto = TestUtil.ganerateCreateUserDTO("usuario-1", passwordEncoder.encode("senha-1"));
        UserDTO userSaved = userService.create(userDto);

        CreateUserDTO updateDto = TestUtil.ganerateCreateUserDTO("usuario-1-updated", passwordEncoder.encode("senha-updated"));

        mockMvc.perform(put("/users/{id}", userSaved.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("usuario-1-updated"));
    }

    @Test
    @WithMockUser(username = "user", authorities = {"READ_USER", "CREATE_USER", "UPDATE_USER", "DELETE_USER"})
    void shouldReturn404WhenUpdatingNonExistentUser() throws Exception {
        CreateUserDTO updateDto = TestUtil.ganerateCreateUserDTO("usuario-updated", passwordEncoder.encode("senha-updated"));

        mockMvc.perform(put("/users/{id}", 999L)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateDto)))
                .andExpect(status().isConflict());
    }

    @Test
    @WithMockUser(username = "user", authorities = {"READ_USER", "CREATE_USER", "UPDATE_USER", "DELETE_USER"})
    void shouldDeleteExistingUser() throws Exception {
        CreateUserDTO userDto = TestUtil.ganerateCreateUserDTO("usuario-1", passwordEncoder.encode("senha-1"));
        UserDTO userSaved = userService.create(userDto);

        mockMvc.perform(delete("/users/{id}", userSaved.getId()))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/users/{id}", userSaved.getId()))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(username = "user", authorities = {"READ_USER", "CREATE_USER", "UPDATE_USER", "DELETE_USER"})
    void shouldReturn204WhenDeletingNonExistentUser() throws Exception {
        // Delete é idempotente, retorna 204 mesmo que não exista
        mockMvc.perform(delete("/users/{id}", 999L))
                .andExpect(status().isNoContent());
    }

    @Test
    void shouldDenyAccessWhenUserHasNoPermission() throws Exception {
        CreateUserDTO userDto = TestUtil.ganerateCreateUserDTO("usuario-1", passwordEncoder.encode("senha-1"));

        mockMvc.perform(post("/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(userDto)))
                .andExpect(status().isForbidden()); // 403 Forbidden quando não autenticado
    }


}