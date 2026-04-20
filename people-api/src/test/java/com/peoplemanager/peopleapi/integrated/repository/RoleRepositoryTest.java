package com.peoplemanager.peopleapi.integrated.repository;

import com.peoplemanager.peopleapi.entity.Permission;
import com.peoplemanager.peopleapi.entity.Role;
import com.peoplemanager.peopleapi.repository.RoleRepository;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
public class RoleRepositoryTest {

    @Autowired
    private RoleRepository repository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void shouldSaveAndFindRoleByName() {
        // ARRANGE
        Role role = new Role();
        role.setName("ROLE_TESTE");

        repository.save(role);

        // Forçamos a ida ao banco e limpamos o cache
        repository.flush();
        entityManager.clear();

        // ACT
        boolean exists = repository.existsByName("ROLE_TESTE");
        boolean notExists = repository.existsByName("ROLE_NO_EXIST");

        // ASSERT
        assertTrue(exists, "A role ROLE_TESTE deveria existir no banco");
        assertFalse(notExists, "A role ROLE_USER não deveria existir");
    }

    @Test
    void shouldFindRoleWithPermissionsCorrecty() {
        // ARRANGE - Criando a estrutura no banco
        Permission p1 = new Permission();
        p1.setName("EDIT_USERS");
        entityManager.persist(p1);

        Role role = new Role();
        role.setName("ROLE_EDITOR");
        role.setPermissions(Set.of(p1));

        Role saved = repository.save(role);

        repository.flush();
        entityManager.clear(); // O "Reset" fundamental

        // ACT
        Role found = repository.findById(saved.getId()).orElseThrow();

        // ASSERT
        assertNotNull(found);
        assertEquals("ROLE_EDITOR", found.getName());
        // Aqui testamos se o @ManyToMany e o @JoinTable funcionaram fisicamente
        assertEquals(1, found.getPermissions().size());
        assertTrue(found.getPermissions().stream().anyMatch(p -> p.getName().equals("EDIT_USERS")));
    }

    @Test
    void shouldDeleteRoleAndClearJoinTable() {
        // ARRANGE
        Permission p1 = new Permission();
        p1.setName("DELETE_PRIVILEGE");
        entityManager.persist(p1);

        Role role = new Role();
        role.setName("ROLE_TEMP");
        role.setPermissions(Set.of(p1));
        Role saved = repository.save(role);

        repository.flush();
        entityManager.clear();

        // ACT
        repository.deleteById(saved.getId());
        repository.flush();
        entityManager.clear();

        // ASSERT
        Optional<Role> result = repository.findById(saved.getId());
        assertFalse(result.isPresent(), "A role deveria ter sido removida do banco");

        // Verificação extra: A permissão ainda deve existir (pois o delete da role não deve apagar a permissão)
        Permission pFound = entityManager.find(Permission.class, p1.getId());
        assertNotNull(pFound, "A permissão não deve ser apagada quando a role é deletada");
    }

    @Test
    void shouldUpdateRoleNameSuccessfully() {
        // ARRANGE
        Role role = new Role();
        role.setName("OLD_NAME");
        Role saved = repository.save(role);
        repository.flush();
        entityManager.clear();

        // ACT
        Role toUpdate = repository.findById(saved.getId()).orElseThrow(()
                -> new AssertionError("Role não encontrada para atualização!"));
        toUpdate.setName("NEW_NAME");
        repository.save(toUpdate);
        repository.flush();
        entityManager.clear();

        // ASSERT
        Role found = repository.findById(saved.getId()).orElseThrow(()
                -> new AssertionError("Role não encontrada"));
        assertEquals("NEW_NAME", found.getName());
    }
}
