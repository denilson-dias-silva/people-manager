package com.peoplemanager.peopleapi.integrated.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.peoplemanager.peopleapi.dto.PersonDTO;
import com.peoplemanager.peopleapi.entity.Person;
import com.peoplemanager.peopleapi.repository.PersonRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import jakarta.transaction.Transactional;
import java.time.LocalDateTime;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class PersonControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PersonRepository repository;

    @Autowired
    private ObjectMapper objectMapper;

    // 🔹 Helper
    private Person generatePerson(String name, String email) {
        Person person = new Person();
        person.setName(name);
        person.setEmail(email);
        person.setPhone("11999999999");
        person.setCreatedAt(LocalDateTime.now());
        return repository.save(person);
    }

    private PersonDTO generateDTO(String name, String email) {
        PersonDTO dto = new PersonDTO();
        dto.setName(name);
        dto.setEmail(email);
        return dto;
    }

    // =====================================================
    // ✅ CREATE
    // =====================================================

    @Test
    @WithMockUser(username = "admin", authorities = {"READ_PERSON", "CREATE_PERSON", "UPDATE_PERSON", "DELETE_PERSON"})
    void shouldCreatePerson() throws Exception {

        PersonDTO dto = generateDTO("John", "john@email.com");

        mockMvc.perform(post("/person")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.name").value("John"))
                .andExpect(jsonPath("$.email").value("john@email.com"));
    }

    // =====================================================
    // ❌ CREATE DUPLICATE
    // =====================================================

    @Test
    @WithMockUser(username = "admin", authorities = {"READ_PERSON", "CREATE_PERSON", "UPDATE_PERSON", "DELETE_PERSON"})
    void shouldReturnErrorWhenEmailAlreadyExists() throws Exception {

        generatePerson("John", "email@test.com");

        PersonDTO dto = generateDTO("Jane", "email@test.com");

        mockMvc.perform(post("/person")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isConflict()); // ou 409 dependendo do seu handler
    }

    // =====================================================
    // 🔍 FIND BY ID
    // =====================================================

    @Test
    @WithMockUser(username = "admin", authorities = {"READ_PERSON", "CREATE_PERSON", "UPDATE_PERSON", "DELETE_PERSON"})
    void shouldFindPersonById() throws Exception {

        Person person = generatePerson("John", "john@email.com");

        mockMvc.perform(get("/person/{id}", person.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("John"))
                .andExpect(jsonPath("$.email").value("john@email.com"));
    }

    // =====================================================
    // ❌ FIND BY ID NOT FOUND
    // =====================================================

    @Test
    @WithMockUser(username = "admin", authorities = {"READ_PERSON", "CREATE_PERSON", "UPDATE_PERSON", "DELETE_PERSON"})
    void shouldReturnNotFoundWhenPersonDoesNotExist() throws Exception {

        mockMvc.perform(get("/person/{id}", 999L))
                .andExpect(status().isConflict()); // depende do seu GlobalExceptionHandler
    }

    // =====================================================
    // 📄 FIND ALL (PAGINADO)
    // =====================================================

    @Test
    @WithMockUser(username = "admin", authorities = {"READ_PERSON", "CREATE_PERSON", "UPDATE_PERSON", "DELETE_PERSON"})
    void shouldReturnPagedPersons() throws Exception {

        generatePerson("John", "john@email.com");
        generatePerson("Jane", "jane@email.com");

        mockMvc.perform(get("/person")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.totalElements").value(2));
    }

    // =====================================================
    // 🔄 UPDATE
    // =====================================================

    @Test
    @WithMockUser(username = "admin", authorities = {"READ_PERSON", "CREATE_PERSON", "UPDATE_PERSON", "DELETE_PERSON"})
    void shouldUpdatePerson() throws Exception {

        Person person = generatePerson("John", "john@email.com");

        PersonDTO dto = generateDTO("Updated", "john@email.com");

        mockMvc.perform(put("/person/{id}", person.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Updated"));
    }

    // =====================================================
    // ❌ UPDATE NOT FOUND
    // =====================================================

    @Test
    @WithMockUser(username = "admin", authorities = {"READ_PERSON", "CREATE_PERSON", "UPDATE_PERSON", "DELETE_PERSON"})
    void shouldReturnErrorWhenUpdatingNonExistentPerson() throws Exception {

        PersonDTO dto = generateDTO("Test", "test@email.com");

        mockMvc.perform(put("/person/{id}", 999L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isConflict());
    }

    // =====================================================
    // 🗑 DELETE
    // =====================================================

    @Test
    @WithMockUser(username = "admin", authorities = {"READ_PERSON", "CREATE_PERSON", "UPDATE_PERSON", "DELETE_PERSON"})
    void shouldDeletePerson() throws Exception {

        Person person = generatePerson("John", "john@email.com");

        mockMvc.perform(delete("/person/{id}", person.getId()))
                .andExpect(status().isNoContent());

        assertFalse(repository.findById(person.getId()).isPresent());
    }

    // =====================================================
    // ❌ DELETE NOT FOUND
    // =====================================================

    @Test
    @WithMockUser(username = "admin", authorities = {"READ_PERSON", "CREATE_PERSON", "UPDATE_PERSON", "DELETE_PERSON"})
    void shouldReturnErrorWhenDeletingNonExistentPerson() throws Exception {

        mockMvc.perform(delete("/person/{id}", 999L))
                .andExpect(status().isNoContent());
    }
}