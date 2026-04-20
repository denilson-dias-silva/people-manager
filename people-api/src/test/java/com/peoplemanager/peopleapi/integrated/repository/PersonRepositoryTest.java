package com.peoplemanager.peopleapi.integrated.repository;

import com.peoplemanager.peopleapi.entity.Person;
import com.peoplemanager.peopleapi.repository.PersonRepository;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
public class PersonRepositoryTest {

    @Autowired
    private PersonRepository repository;

    @Autowired
    private EntityManager entityManager; // Use o javax.persistence ou jakarta.persistence

    @Test
    void shouldSavePerson() {
        // 1. Arrange (Preparação)
        Person person = generatePerson("John Doe", "john@email.com");

        // 2. Act (Ação - Salva no banco H2)
        Person savedPerson = repository.save(person);

        // 3. Assert (Verificação)

        // Verificamos se o banco gerou um ID
        assertNotNull(savedPerson.getId());
        assertNotNull(savedPerson.getCreatedAt());
    }

	@Test
    void shouldUpdatePerson() {
        Person saved = generatePerson("person1", "john@email.com");
        repository.save(saved);

        // altera
        saved.setName("person2");
        repository.save(saved);

        Optional<Person> result = repository.findById(saved.getId());

        assertTrue(result.isPresent());
        assertEquals("person2", result.get().getName());


    }
    
	@Test
    void shouldDeletePerson() {
        Person saved = generatePerson("person1", "john@email.com");
        repository.save(saved);
        repository.deleteById(saved.getId());

        Optional<Person> result = repository.findById(saved.getId());
        assertFalse(result.isPresent());        
    }

    @Test
    void shouldDeleteAllPersons() {
        // 1. Arrange: Prepara e força a persistência física
        Person person1 = generatePerson("person1", "p1@email.com");
        Person person2 = generatePerson("person2", "p2@email.com");

        repository.save(person1);
        repository.save(person2);

        // Forçamos o Hibernate a enviar os INSERTs e limpamos o cache
        repository.flush();
        entityManager.clear(); // Garante que o findAll abaixo não leia do cache

        // 2. Act: Deleta tudo
        repository.deleteAll();

        // Importante: O deleteAll() do Spring Data JPA geralmente já faz um flush interno,
        // mas se quiser ser 100% rigoroso:
        repository.flush();
        entityManager.clear();

        // 3. Assert: Busca do banco "vazio"
        List<Person> users = repository.findAll();

        assertTrue(users.isEmpty(), "A lista deveria estar vazia após o deleteAll");
    }



    @Test
    void shouldFindById() {
        // Arrange
        Person person = generatePerson("person1", "john@email.com");

        // Act
        // saveAndFlush envia para o banco imediatamente
        Person saved = repository.saveAndFlush(person);

        // Se você não limpar o cache aqui, o findById ainda pode pegar da memória.
        // Por isso o EntityManager.clear() é tão amado em testes integrados.

        Optional<Person> result = repository.findById(saved.getId());

        // Assert
        assertTrue(result.isPresent());
        assertEquals("person1", result.get().getName());
    }

	@Test
    void shouldReturnTrueWhenEmailPersonExists() {
        Person person = generatePerson("person1", "john@email.com");
        repository.save(person);

        boolean result = repository.existsByEmail("john@email.com");
        assertTrue(result);
    }

	@Test
    void shouldReturnTrueWhenEmailPersonNotExists() {
        boolean exists = repository.existsByEmail("ghost");

        assertFalse(exists);
    }

    private Person generatePerson(String name, String email){
        Person person = new Person();

        person.setName(name);
        person.setEmail(email);
	    person.setPhone("11991855119");
	    person.setCreatedAt(LocalDateTime.now());
        return person;
    }

}
