package com.peoplemanager.peopleapi.integrated.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import jakarta.transaction.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class CorreiosControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @WithMockUser(authorities = {"ADMIN"})
    void shouldReturnAddressForValidCep() throws Exception {
        // CEP válido da ViaCEP (CEP de São Paulo)
        String cep = "01310100";

        mockMvc.perform(get("/correios/{cep}", cep))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.logradouro").exists())
                .andExpect(jsonPath("$.localidade").exists());
    }

    @Test
    @WithMockUser(authorities = {"ADMIN"})
    void shouldReturnBadRequestForInvalidCepFormat() throws Exception {
        // CEP inválido (não segue padrão de validação)
        String invalidCep = "123"; // CEP com menos de 8 dígitos

        mockMvc.perform(get("/correios/{cep}", invalidCep))
                .andExpect(status().isBadRequest());
    }
}
