package com.peoplemanager.peopleapi.integrated.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.peoplemanager.peopleapi.dto.user.RoleDTO;
import com.peoplemanager.peopleapi.entity.Role;
import com.peoplemanager.peopleapi.repository.RoleRepository;
import com.peoplemanager.peopleapi.util.TestUtil;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class RoleControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private RoleRepository repository;

    @Autowired
    private ObjectMapper objectMapper;

    private Role generateRole(String name) {
        Role role = TestUtil.ganerateRole(null, name); // ID será gerado pelo banco
        return repository.save(role);
    }

    private RoleDTO generateDTO(String name) {
        return TestUtil.ganerateRoleDTO(null, name); // ID será gerado pelo banco
    }

    @Test
    @WithMockUser(authorities = {"ADMIN"})
    void shouldReturnAllRoles() throws Exception {
        generateRole("ROLE_TEST_1");
        generateRole("ROLE_TEST_2");

        mockMvc.perform(get("/roles"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()", greaterThanOrEqualTo(2)));
    }

    @Test
    @WithMockUser(authorities = {"ADMIN"})
    void shouldReturnRoleById() throws Exception {
        Role role = generateRole("ROLE_TEST");

        mockMvc.perform(get("/roles/{id}", role.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("ROLE_TEST"));
    }

    @Test
    @WithMockUser(authorities = {"ADMIN"})
    void shouldReturn404IfRoleDoesNotExist() throws Exception {
        mockMvc.perform(get("/roles/{id}", 999L))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(authorities = {"ADMIN"})
    void shouldCreateNewRole() throws Exception {
        RoleDTO dto = generateDTO("ROLE_NEW");

        mockMvc.perform(post("/roles")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.name").value("ROLE_NEW"));
    }

    @Test
    @WithMockUser(authorities = {"ADMIN"})
    void shouldCreateRoleSuccessfully() throws Exception {
        RoleDTO dto = generateDTO("ROLE_SUCCESSFUL");

        mockMvc.perform(post("/roles")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.name").value("ROLE_SUCCESSFUL"));
    }

    @Test
    @WithMockUser(authorities = {"ADMIN"})
    void shouldReturnConflictWhenRoleNameAlreadyExists() throws Exception {
        generateRole("ROLE_EXISTING");
        RoleDTO dto = generateDTO("ROLE_EXISTING");

        mockMvc.perform(post("/roles")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isConflict());
    }

    @Test
    @WithMockUser(authorities = {"ADMIN"})
    void shouldUpdateExistingRole() throws Exception {
        Role role = generateRole("ROLE_OLD");

        RoleDTO updateDto = generateDTO("ROLE_UPDATED");

        mockMvc.perform(put("/roles/{id}", role.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("ROLE_UPDATED"));
    }

    @Test
    @WithMockUser(authorities = {"ADMIN"})
    void shouldReturn404WhenUpdatingNonExistentRole() throws Exception {
        RoleDTO dto = generateDTO("ROLE_UPDATE");

        mockMvc.perform(put("/roles/{id}", 999L)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(authorities = {"ADMIN"})
    void shouldDeleteExistingRole() throws Exception {
        Role role = generateRole("ROLE_TO_DELETE");

        mockMvc.perform(delete("/roles/{id}", role.getId()))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/roles/{id}", role.getId()))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(authorities = {"ADMIN"})
    void shouldReturn204WhenDeletingNonExistentRole() throws Exception {
        // Delete é idempotente, retorna 204 mesmo que não exista
        mockMvc.perform(delete("/roles/{id}", 999L))
                .andExpect(status().isNoContent());
    }
}
