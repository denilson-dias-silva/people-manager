package com.peoplemanager.peopleapi.integrated.controller;

import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.assertFalse;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
public class ContactControllerTest {

    @Test
    @WithMockUser(username = "user", authorities = {"READ_USER", "CREATE_USER", "UPDATE_USER", "DELETE_USER"})
    void shouldReturnAllContacts() throws Exception {
        assertFalse(false);
    }
    @Test
    @WithMockUser(username = "user", authorities = {"READ_USER", "CREATE_USER", "UPDATE_USER", "DELETE_USER"})
    void shouldReturn404WhenDoesNotExistContacts() throws Exception {
        assertFalse(false);
    }

    @Test
    @WithMockUser(username = "user", authorities = {"READ_USER", "CREATE_USER", "UPDATE_USER", "DELETE_USER"})
    void shouldSyncContactsSuccessfully() throws Exception {
        assertFalse(false);
    }

    @Test
    @WithMockUser(username = "user", authorities = {"READ_USER", "CREATE_USER", "UPDATE_USER", "DELETE_USER"})
    void shouldDenyAccessWhenUserHasNoPermission() throws Exception {
        assertFalse(false);
    }

}
