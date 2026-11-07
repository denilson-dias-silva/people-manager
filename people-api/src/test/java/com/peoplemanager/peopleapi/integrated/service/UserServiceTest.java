package com.peoplemanager.peopleapi.integrated.service;

import com.peoplemanager.peopleapi.dto.user.CreateUserDTO;
import com.peoplemanager.peopleapi.dto.user.UserDTO;
import com.peoplemanager.peopleapi.entity.User;
import com.peoplemanager.peopleapi.exception.BusinessException;
import com.peoplemanager.peopleapi.exception.ResourceNotFoundException;
import com.peoplemanager.peopleapi.repository.UserRepository;
import com.peoplemanager.peopleapi.service.UserService;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional // Limpa o banco após cada teste
public class UserServiceTest {

	@Autowired
	private UserService userService;

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private EntityManager entityManager;

	@Test
	void shouldCreateUserSuccessfully() {
		// ARRANGE
		// Usamos IDs 1 e 2 que sabemos que existem via Migration (ROLE_ADMIN, ROLE_USER)
		CreateUserDTO dto = generateCreateUserDTO("novo_usuario","senha123", Set.of(1L, 2L));

		// ACT
		UserDTO result = userService.create(dto);

		// ASSERT
		assertNotNull(result.getId());
		assertEquals("novo_usuario", result.getUsername());
		assertEquals("novo_usuario", result.getName());
		assertEquals("novo_usuario@example.com", result.getEmail());

		// Verificação física no banco
		entityManager.flush();
		entityManager.clear();

		User userInDb = userRepository.findById(result.getId()).orElseThrow();
		assertEquals(2, userInDb.getRoles().size());
		// A senha não pode ser "senha123" (deve estar criptografada)
		assertNotEquals("senha123", userInDb.getPassword());
	}

	@Test
	void shouldThrowExceptionWhenUsernameAlreadyExists() {
		// ARRANGE - "user_admin" já existe na sua Migration
		CreateUserDTO dto = generateCreateUserDTO("user_admin","qualquer_coisa", Set.of(1L));

		// ACT & ASSERT
		BusinessException ex = assertThrows(BusinessException.class, () -> userService.create(dto));
		assertEquals("Username already exists", ex.getMessage());
	}

	@Test
	void shouldUpdateUserSuccessfully() {
		// ARRANGE
		// Vamos usar o "user_default" (ID 2L) que já existe no sistema
		Long targetId = 2L;
		CreateUserDTO updateDto = generateCreateUserDTO("user_default_updated","nova_senha_456", Set.of(1L));

		// ACT
		UserDTO result = userService.update(targetId, updateDto);

		// ASSERT
		assertEquals("user_default_updated", result.getUsername());

		entityManager.flush();
		entityManager.clear();

		User updatedInDb = userRepository.findById(targetId).orElseThrow();
		assertEquals("user_default_updated", updatedInDb.getUsername());
		assertTrue(updatedInDb.getRoles().stream().anyMatch(r -> r.getName().equals("ROLE_ADMIN")));
	}

	@Test
	void shouldFindUserById() {
		// ACT - Usando o user_admin (ID 1L) da Migration
		UserDTO result = userService.findById(1L);

		// ASSERT
		assertNotNull(result);
		assertEquals("user_admin", result.getUsername());
	}

	@Test
	void shouldThrowExceptionWhenUserNotFound() {
		// ACT & ASSERT
		assertThrows(ResourceNotFoundException.class, () -> userService.findById(999L));
	}

	@Test
	void shouldDeleteUser() {
		// ARRANGE - Usando o user_default da Migration
		Long targetId = 2L;

		// ACT
		userService.delete(targetId);

		entityManager.flush();
		entityManager.clear();

		// ASSERT
		assertFalse(userRepository.findById(targetId).isPresent());
	}

	private CreateUserDTO generateCreateUserDTO(String name, String password, Set<Long> role){
        CreateUserDTO dto = new CreateUserDTO();
        dto.setUsername(name);
        dto.setPassword(password);
		dto.setName(name);
		dto.setEmail(name + "@example.com");
		dto.setRoleIds(role);
		return dto;
	}
}
