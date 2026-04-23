package com.peoplemanager.peopleapi.integrated.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.peoplemanager.peopleapi.dto.LoginRequestDTO;
import com.peoplemanager.peopleapi.dto.RefreshTokenRequestDTO;
import com.peoplemanager.peopleapi.entity.Role;
import com.peoplemanager.peopleapi.entity.User;
import com.peoplemanager.peopleapi.repository.UserRepository;
import com.peoplemanager.peopleapi.util.TestUtil;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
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
    private ObjectMapper objectMapper;

    //Login
    @Test
    void shouldAuthenticateUserAndReturnTokensWhenCredentialsAreValid() throws Exception {
        User user = TestUtil.ganerateUser(1L, "john", passwordEncoder.encode("123"));
        userRepository.save(user);

        LoginRequestDTO dto = generateLoginRequestDTO("john", "123");

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").exists())
                .andExpect(jsonPath("$.refreshToken").exists());
    }

    //@Test
    //@WithMockUser(username = "admin", authorities = {"READ_PERSON", "CREATE_PERSON", "UPDATE_PERSON", "DELETE_PERSON"})
    void shouldReturn401WhenPasswordIsIncorrect()  throws Exception {

    }

    //@Test
    //@WithMockUser(username = "admin", authorities = {"READ_PERSON", "CREATE_PERSON", "UPDATE_PERSON", "DELETE_PERSON"})
    void shouldReturn404WhenUserDoesNotExist()  throws Exception {

    }


    //refresh
    //@Test
    //@WithMockUser(username = "admin", authorities = {"READ_PERSON", "CREATE_PERSON", "UPDATE_PERSON", "DELETE_PERSON"})
    void shouldGenerateNewAccessTokenWhenRefreshTokenIsValid()  throws Exception {

    }

    //@Test
    //@WithMockUser(username = "admin", authorities = {"READ_PERSON", "CREATE_PERSON", "UPDATE_PERSON", "DELETE_PERSON"})
    void shouldReturn403WhenRefreshTokenIsExpiredOrInvalid()  throws Exception {

    }

    //logout
    //@Test
    //@WithMockUser(username = "admin", authorities = {"READ_PERSON", "CREATE_PERSON", "UPDATE_PERSON", "DELETE_PERSON"})
    void shouldDeleteRefreshTokenAndReturnOk()  throws Exception {

    }

    private LoginRequestDTO generateLoginRequestDTO(String name, String pass){
        LoginRequestDTO dto = new LoginRequestDTO();
        dto.setUsername(name);
        dto.setPassword(pass);
        return dto;
    }

    private RefreshTokenRequestDTO generateRefreshTokenRequestDTO(String token){
        RefreshTokenRequestDTO dto = new RefreshTokenRequestDTO();
        dto.setRefreshToken(token);
        return dto;
    }




}