package com.peoplemanager.peopleapi.unit;

import com.peoplemanager.peopleapi.dto.CreateUserDTO;
import com.peoplemanager.peopleapi.dto.UserDTO;
import com.peoplemanager.peopleapi.entity.Role;
import com.peoplemanager.peopleapi.entity.User;
import com.peoplemanager.peopleapi.exception.BusinessException;
import com.peoplemanager.peopleapi.mapper.UserMapper;
import com.peoplemanager.peopleapi.repository.RoleRepository;
import com.peoplemanager.peopleapi.repository.UserRepository;
import com.peoplemanager.peopleapi.service.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository repository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private UserMapper mapper;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService service;

    // =========================
    // CREATE
    // =========================

    @Test
    void shouldCreateUserSuccessfully() {
        // Arrange
        CreateUserDTO dto = new CreateUserDTO();
        dto.setUsername("user1");
        dto.setPassword("123");
        dto.setRoleIds(Set.of(1L));

        User user = new User();
        user.setUsername("user1");

        User saved = new User();
        saved.setId(1L);
        saved.setUsername("user1");

        UserDTO response = new UserDTO();
        response.setUsername("user1");

        when(repository.existsByUsername("user1")).thenReturn(false);
        when(mapper.toEntity(dto)).thenReturn(user);
        when(roleRepository.findAllById(any())).thenReturn(List.of(new Role()));
        when(passwordEncoder.encode("123")).thenReturn("encoded");
        when(repository.save(user)).thenReturn(saved);
        when(mapper.toDTO(saved)).thenReturn(response);

        // Act
        UserDTO result = service.create(dto);

        // Assert
        assertNotNull(result);
        assertEquals("user1", result.getUsername());

        verify(repository).save(user);
        verify(passwordEncoder).encode("123");
    }

    @Test
    void shouldThrowExceptionWhenUsernameAlreadyExists() {
        // Arrange
        CreateUserDTO dto = new CreateUserDTO();
        dto.setUsername("admin");

        when(repository.existsByUsername("admin")).thenReturn(true);

        // Act + Assert
        assertThrows(BusinessException.class, () -> service.create(dto));

        verify(repository, never()).save(any());
    }

    // =========================
    // UPDATE
    // =========================

    @Test
    void shouldUpdateUserSuccessfully() {
        // Arrange
        Long id = 1L;

        CreateUserDTO dto = new CreateUserDTO();
        dto.setUsername("novo");
        dto.setPassword("123");
        dto.setRoleIds(Set.of(1L));

        User existing = new User();
        existing.setId(id);
        existing.setUsername("antigo");

        UserDTO response = new UserDTO();
        response.setUsername("novo");

        when(repository.findById(id)).thenReturn(Optional.of(existing));
        when(repository.existsByUsername("novo")).thenReturn(false);
        when(passwordEncoder.encode("123")).thenReturn("encoded");
        when(roleRepository.findAllById(any())).thenReturn(List.of(new Role()));
        when(repository.save(existing)).thenReturn(existing);
        when(mapper.toDTO(existing)).thenReturn(response);

        // Act
        UserDTO result = service.update(id, dto);

        // Assert
        assertEquals("novo", result.getUsername());

        verify(repository).save(existing);
        verify(passwordEncoder).encode("123");
    }

    @Test
    void shouldThrowExceptionWhenUserNotFoundOnUpdate() {
        // Arrange
        when(repository.findById(any())).thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(BusinessException.class, () -> service.update(1L, new CreateUserDTO()));
    }

    @Test
    void shouldThrowExceptionWhenUpdatingToExistingUsername() {
        // Arrange
        Long id = 1L;

        User existing = new User();
        existing.setUsername("user1");

        CreateUserDTO dto = new CreateUserDTO();
        dto.setUsername("admin");

        when(repository.findById(id)).thenReturn(Optional.of(existing));
        when(repository.existsByUsername("admin")).thenReturn(true);

        // Act + Assert
        assertThrows(BusinessException.class, () -> service.update(id, dto));
    }

    // =========================
    // DELETE
    // =========================

    @Test
    void shouldDeleteUser() {
        // Act
        service.delete(1L);

        // Assert
        verify(repository).deleteById(1L);
    }

    // =========================
    // FIND ALL
    // =========================

    @Test
    void shouldReturnAllUsers() {
        // Arrange
        User user = new User();
        user.setUsername("user1");

        UserDTO dto = new UserDTO();
        dto.setUsername("user1");

        when(repository.findAll()).thenReturn(List.of(user));
        when(mapper.toDTO(user)).thenReturn(dto);

        // Act
        List<UserDTO> result = service.findAll();

        // Assert
        assertEquals(1, result.size());
        assertEquals("user1", result.getFirst().getUsername());
    }

    // =========================
    // FIND BY ID
    // =========================

    @Test
    void shouldReturnUserById() {
        // Arrange
        User user = new User();
        user.setId(1L);
        user.setUsername("user1");

        UserDTO dto = new UserDTO();
        dto.setUsername("user1");

        when(repository.findById(1L)).thenReturn(Optional.of(user));
        when(mapper.toDTO(user)).thenReturn(dto);

        // Act
        UserDTO result = service.findById(1L);

        // Assert
        assertEquals("user1", result.getUsername());
    }

    @Test
    void shouldThrowExceptionWhenUserNotFound() {
        // Arrange
        when(repository.findById(any())).thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(BusinessException.class, () -> service.findById(1L));
    }
}