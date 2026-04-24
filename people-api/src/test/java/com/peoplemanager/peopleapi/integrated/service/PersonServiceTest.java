package com.peoplemanager.peopleapi.integrated.service;

import com.peoplemanager.peopleapi.dto.PersonDTO;
import com.peoplemanager.peopleapi.entity.Person;
import com.peoplemanager.peopleapi.exception.BusinessException;
import com.peoplemanager.peopleapi.exception.ResourceNotFoundException;
import com.peoplemanager.peopleapi.repository.PersonRepository;
import com.peoplemanager.peopleapi.service.PersonService;
import jakarta.transaction.Transactional;
import jakarta.validation.ConstraintViolationException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
public class PersonServiceTest {

	@Autowired
	private PersonRepository repository;

	@Autowired
	private PersonService service;

	@Test
	void shouldCreatePerson() {
		PersonDTO dto = generatePersonDTO("John", "john@email.com");
		PersonDTO result = service.create(dto);

		assertNotNull(result.getId());
		assertTrue(repository.existsByEmail("john@email.com"));
	}

	@Test
	void shouldThrowExceptionWhenEmailAlreadyExists() {
		// já existe
		Person person = generatePerson("John", "john@email.com");
		repository.save(person);
		// tentativa duplicada
		PersonDTO dto = generatePersonDTO("Jane","john@email.com");

		assertThrows(BusinessException.class, () -> {
			service.create(dto);
		});
	}

	@Test
	void shouldUpdatePerson() {
		Person persoToSave = generatePerson("John", "john@email.com");
		Person person = repository.save(persoToSave);

		PersonDTO dto = generatePersonDTO("Updated", "john@email.com");
		PersonDTO updated = service.update(person.getId(), dto);

		assertEquals("Updated", updated.getName());
	}

	@Test
	void shouldDeletePerson() {
		Person person = repository.save(generatePerson("John", "john@email.com"));

		service.delete(person.getId());

		assertFalse(repository.findById(person.getId()).isPresent());
	}

	@Test
	void shouldThrowExceptionWhenPersonNotFound() {
		assertThrows(ResourceNotFoundException.class, () -> {
			service.findById(999L);
		});
	}

	private Person generatePerson(String name, String email){
		Person person = new Person();

		person.setName(name);
		person.setEmail(email);
		person.setPhone("11991855119");
		person.setCreatedAt(LocalDateTime.now());
		return person;
	}

	private PersonDTO generatePersonDTO(String name, String email){
		PersonDTO dto = new PersonDTO();
		dto.setName(name);
		dto.setEmail(email);
		return dto;
	}

}
