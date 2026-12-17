package com.peoplemanager.peopleapi.unit;

import com.peoplemanager.peopleapi.dto.user.CreateUserDTO;
import com.peoplemanager.peopleapi.dto.user.UserDTO;
import com.peoplemanager.peopleapi.entity.Role;
import com.peoplemanager.peopleapi.entity.User;
import com.peoplemanager.peopleapi.exception.BusinessException;
import com.peoplemanager.peopleapi.exception.ResourceNotFoundException;
import com.peoplemanager.peopleapi.mapper.UserMapper;
import com.peoplemanager.peopleapi.repository.RoleRepository;
import com.peoplemanager.peopleapi.repository.UserRepository;
import com.peoplemanager.peopleapi.service.UserService;
import com.peoplemanager.peopleapi.util.TestUtil;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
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
        CreateUserDTO dto = TestUtil.ganerateCreateUserDTO("user1","123");
        User user = TestUtil.ganerateUser(1L, "user1", "123");
        User saved = TestUtil.ganerateUser(1L, "user1", "123");
        UserDTO response = TestUtil.ganerateUserDTO(1L,"user1");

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
        CreateUserDTO dto = TestUtil.ganerateCreateUserDTO("admin","123");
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

        CreateUserDTO dto = TestUtil.ganerateCreateUserDTO("novo","123");
        User existing = TestUtil.ganerateUser(id, "antigo", "123");
        UserDTO response = TestUtil.ganerateUserDTO(id, "novo");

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

        User existing = TestUtil.ganerateUser(id, "user1", null);
        CreateUserDTO dto = TestUtil.ganerateCreateUserDTO("admin",null);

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
        var pageable = PageRequest.of(0, 5);
        User user = new User();
        user.setUsername("user1");

        UserDTO dto = new UserDTO();
        dto.setUsername("user1");

        when(repository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(user), pageable, 1));
        when(mapper.toDTO(user)).thenReturn(dto);

        // Act
        Page<UserDTO> result = service.findAll(pageable);

        // Assert
        assertEquals(1, result.getContent().size());
        assertEquals("user1", result.getContent().getFirst().getUsername());
        verify(repository).findAll(pageable);
    }

    // =========================
    // FIND BY ID
    // =========================

    @Test
    void shouldReturnUserById() {
        // Arrange
        User user = TestUtil.ganerateUser(1L, "user1", null);
        UserDTO dto = TestUtil.ganerateUserDTO(1L, "user1");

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
        assertThrows(ResourceNotFoundException.class, () -> service.findById(1L));
    }

    // =========================
    // FIND BY NAME
    // =========================

    @Test
    void shouldFindUsersByName() {
        var pageable = PageRequest.of(0, 5);
        User user = TestUtil.ganerateUser(1L, "user1", null);
        UserDTO dto = TestUtil.ganerateUserDTO(1L, "user1");

        when(repository.findByNameContainingIgnoreCase("user", pageable))
                .thenReturn(new PageImpl<>(List.of(user), pageable, 1));
        when(mapper.toDTO(user)).thenReturn(dto);

        Page<UserDTO> result = service.findByName("user", pageable);

        assertEquals(1, result.getContent().size());
        assertEquals("user1", result.getContent().getFirst().getUsername());
        verify(repository).findByNameContainingIgnoreCase("user", pageable);
    }

    // =========================
    // FIND BY ROLE
    // =========================

    @Test
    void shouldFindUsersByRole() {
        var pageable = PageRequest.of(0, 5);
        User user = TestUtil.ganerateUser(1L, "user1", null);
        UserDTO dto = TestUtil.ganerateUserDTO(1L, "user1", "ROLE_USER");

        when(repository.findDistinctByRoles_Name("ROLE_USER", pageable))
                .thenReturn(new PageImpl<>(List.of(user), pageable, 1));
        when(mapper.toDTO(user)).thenReturn(dto);

        Page<UserDTO> result = service.findByRole("ROLE_USER", pageable);

        assertEquals(1, result.getContent().size());
        assertTrue(result.getContent().getFirst().getRoles().contains("ROLE_USER"));
        verify(repository).findDistinctByRoles_Name("ROLE_USER", pageable);
    }
}