package com.peoplemanager.peopleapi.unit;

import com.peoplemanager.peopleapi.dto.user.RoleDTO;
import com.peoplemanager.peopleapi.entity.Role;
import com.peoplemanager.peopleapi.exception.BusinessException;
import com.peoplemanager.peopleapi.exception.ResourceNotFoundException;
import com.peoplemanager.peopleapi.mapper.RoleMapper;
import com.peoplemanager.peopleapi.repository.RoleRepository;
import com.peoplemanager.peopleapi.service.RoleService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class RoleServiceTest {
    @Mock
    private RoleRepository repository;

    @Mock
    private RoleMapper mapper;

    @InjectMocks
    private RoleService service;

    @Test
    void shouldReturnAllRole() {
        // ARRANGE
        Role role = new Role();
        role.setName("ADMIN");

        RoleDTO dto = new RoleDTO();
        dto.setName("ADMIN");

        when(repository.findAll()).thenReturn(List.of(role));
        when(mapper.toDTO(role)).thenReturn(dto);

        // ACT
        List<RoleDTO> result = service.findAll();

        // ASSERT
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("ADMIN", result.get(0).getName());
        verify(repository).findAll();
    }

    @Test
    void shouldReturnRoleById() {
        // Seu código estava correto, mantive a estrutura
        Long id = 1L;
        Role role = new Role();
        role.setId(id);
        role.setName("role1");

        RoleDTO dto = new RoleDTO();
        dto.setId(id);
        dto.setName("role1");

        when(repository.findById(id)).thenReturn(Optional.of(role));
        when(mapper.toDTO(role)).thenReturn(dto);

        RoleDTO result = service.findById(id);

        assertNotNull(result);
        assertEquals("role1", result.getName());
        verify(repository).findById(id);
    }

    @Test
    void shouldCreateRoleSuccessfully() {
        // ARRANGE
        RoleDTO dto = new RoleDTO();
        dto.setName("USER");

        Role entity = new Role();
        entity.setName("USER");

        Role savedEntity = new Role();
        savedEntity.setId(1L);
        savedEntity.setName("USER");

        RoleDTO savedDto = new RoleDTO();
        savedDto.setId(1L);
        savedDto.setName("USER");

        when(repository.existsByName("USER")).thenReturn(false);
        when(mapper.toEntity(dto)).thenReturn(entity);
        when(repository.save(entity)).thenReturn(savedEntity);
        when(mapper.toDTO(savedEntity)).thenReturn(savedDto);

        // ACT
        RoleDTO result = service.create(dto);

        // ASSERT
        assertNotNull(result);
        assertEquals(1L, result.getId());
        verify(repository).save(entity);
    }

    @Test
    void shouldUpdateRoleSuccessfully() {
        // ARRANGE
        Long id = 1L;
        RoleDTO dtoUpdate = new RoleDTO();
        dtoUpdate.setName("NEW_NAME");

        Role roleInDb = new Role();
        roleInDb.setId(id);
        roleInDb.setName("OLD_NAME");

        when(repository.findById(id)).thenReturn(Optional.of(roleInDb));
        when(repository.existsByName("NEW_NAME")).thenReturn(false);
        when(repository.save(any(Role.class))).thenReturn(roleInDb); // O mapper atualiza a roleInDb
        when(mapper.toDTO(any(Role.class))).thenReturn(dtoUpdate);

        // ACT
        RoleDTO result = service.update(id, dtoUpdate);

        // ASSERT
        assertNotNull(result);
        verify(mapper).updateEntityFromDto(dtoUpdate, roleInDb);
        verify(repository).save(roleInDb);
    }

    @Test
    void shouldDeleteRoleSuccessfully() {
        Long id = 1L;

        service.delete(id);

        verify(repository).deleteById(id);
    }

    // --- TESTES DE EXCEÇÃO ---

    @Test
    void shouldThrowExceptionWhenRoleNotFoundOnFindById() {
        when(repository.findById(1L)).thenReturn(Optional.empty());

        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class, () -> service.findById(1L));
        assertEquals("Role not found", ex.getMessage());
    }

    @Test
    void shouldThrowExceptionWhenRoleAlreadyExistOnCreate() {
        RoleDTO dto = new RoleDTO();
        dto.setName("ADMIN");

        when(repository.existsByName("ADMIN")).thenReturn(true);

        assertThrows(BusinessException.class, () -> service.create(dto));
        verify(repository, never()).save(any());
    }

    @Test
    void shouldThrowExceptionWhenRoleNotFoundOnUpdate() {
        when(repository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.update(1L, new RoleDTO()));
    }

    @Test
    void shouldThrowExceptionWhenRoleAlreadyExistOnUpdate() {
        // ARRANGE
        Long id = 1L;
        RoleDTO dto = new RoleDTO();
        dto.setName("EXISTING_ROLE");

        Role roleInDb = new Role();
        roleInDb.setId(id);
        roleInDb.setName("MY_ROLE");

        when(repository.findById(id)).thenReturn(Optional.of(roleInDb));
        when(repository.existsByName("EXISTING_ROLE")).thenReturn(true);

        // ACT & ASSERT
        assertThrows(BusinessException.class, () -> service.update(id, dto));
        verify(repository, never()).save(any());
    }
}
