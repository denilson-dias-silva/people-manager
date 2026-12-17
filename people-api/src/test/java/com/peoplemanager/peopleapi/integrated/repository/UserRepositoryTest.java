package com.peoplemanager.peopleapi.integrated.repository;

import com.peoplemanager.peopleapi.entity.Role;
import com.peoplemanager.peopleapi.entity.User;
import com.peoplemanager.peopleapi.enums.UserStatus;
import com.peoplemanager.peopleapi.repository.UserRepository;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class UserRepositoryTest {

    @Autowired
    private UserRepository repository;

    @Autowired
    private EntityManager entityManager;

    // ✅ CREATE + FIND BY ID
    @Test
    void shouldSaveAndFindById() {
        User saved = generateUser("user1");
        repository.save(saved);

        Optional<User> result = repository.findById(saved.getId());

        assertTrue(result.isPresent());
        assertEquals("user1", result.get().getUsername());
    }

    // ✅ FIND BY USERNAME
    @Test
    void shouldFindByUsername() {
        User saved = generateUser("user1");
        repository.save(saved);

        Optional<User> result = repository.findByUsername("user1");

        assertTrue(result.isPresent());
        assertEquals("user1", result.get().getUsername());
    }

    @Test
    void shouldFindUsersByPartialNameIgnoringCase() {
        repository.save(generateUser("Ana Silva"));
        repository.save(generateUser("ana souza"));

        Page<User> result = repository.findByNameContainingIgnoreCase("ANA", PageRequest.of(0, 10));

        assertEquals(2, result.getContent().size());
    }

    @Test
    void shouldFindUsersByRole() {
        Role role = new Role();
        role.setName("ROLE_TEST_SEARCH");
        entityManager.persist(role);

        User user = generateUser("role-search-user");
        user.setRoles(Set.of(role));
        repository.save(user);
        repository.flush();
        entityManager.clear();

        Page<User> result = repository.findDistinctByRoles_Name(
                "ROLE_TEST_SEARCH",
                PageRequest.of(0, 10)
        );

        assertEquals(1, result.getContent().size());
        assertEquals("role-search-user", result.getContent().getFirst().getUsername());
    }

    // ❌ USERNAME NÃO EXISTE
    @Test
    void shouldReturnEmptyWhenUsernameNotFound() {
        Optional<User> result = repository.findByUsername("ghost");

        assertFalse(result.isPresent());
    }

    // ✅ EXISTS BY USERNAME
    @Test
    void shouldReturnTrueWhenUserExists() {
        User saved = generateUser("user1");
        repository.save(saved);

        boolean exists = repository.existsByUsername("user1");

        assertTrue(exists);
    }

    // ❌ EXISTS FALSE
    @Test
    void shouldReturnFalseWhenUserDoesNotExist() {
        boolean exists = repository.existsByUsername("ghost");

        assertFalse(exists);
    }

    // 🔄 UPDATE
    @Test
    void shouldUpdateUser() {
        User saved = generateUser("user1");
        repository.save(saved);

        // altera
        saved.setUsername("updatedUser");
        repository.save(saved);

        Optional<User> result = repository.findById(saved.getId());

        assertTrue(result.isPresent());
        assertEquals("updatedUser", result.get().getUsername());
    }

    // 🗑 DELETE
    @Test
    void shouldDeleteUser() {
        User saved = generateUser("user1");
        repository.save(saved);
        repository.deleteById(saved.getId());

        Optional<User> result = repository.findById(saved.getId());

        assertFalse(result.isPresent());
    }

    // 🗑 DELETE ALL (extra profissional)
    @Test
    void shouldDeleteAllUsers() {
        User user1 = generateUser("user1");
        User user2 = generateUser("user2");

        repository.save(user1);
        repository.save(user2);
        repository.deleteAll();

        List<User> users = repository.findAll();

        assertTrue(users.isEmpty());
    }

    private User generateUser(String username) {
        User user = new User();
        user.setUsername(username);
        user.setPassword("123");
        user.setName(username);
        user.setEmail(username + "@example.com");
        user.setStatus(UserStatus.PENDING.getId());
        return user;
    }

}