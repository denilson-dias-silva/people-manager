package com.peoplemanager.peopleapi.unit;

import com.peoplemanager.peopleapi.dto.contacts.PersonDTO;
import com.peoplemanager.peopleapi.entity.Person;
import com.peoplemanager.peopleapi.exception.BusinessException;
import com.peoplemanager.peopleapi.exception.ResourceNotFoundException;
import com.peoplemanager.peopleapi.mapper.PersonMapper;
import com.peoplemanager.peopleapi.repository.PersonRepository;
import com.peoplemanager.peopleapi.service.PersonService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class PersonServiceTest {

	@Mock
    private PersonRepository repository;

    @Mock
    private PersonMapper mapper;

    @InjectMocks
    private PersonService service;


    @Test
    void shouldCreatePersonSuccessfully() {
        // ARRANGE ***********************************************************************************
        PersonDTO dtoToSave = new PersonDTO();
        dtoToSave.setEmail("email@teste.com");
        dtoToSave.setName("John Doe");
        dtoToSave.setPhone("11991855119");

        // O DTO que esperamos receber de volta (com ID)
        PersonDTO dtoSaved = new PersonDTO();
        dtoSaved.setId(1L);
        dtoSaved.setEmail("email@teste.com");
        dtoSaved.setName("John Doe");
        dtoSaved.setPhone("11991855119");

        // A entidade que o Mapper vai gerar
        Person personToSave = new Person();
        personToSave.setEmail("email@teste.com");
        personToSave.setName("John Doe");
        personToSave.setPhone("11991855119");

        // A entidade que simulamos vir do banco (com ID e Data)
        Person personSaved = new Person();
        personSaved.setId(1L);
        personSaved.setEmail("email@teste.com");
        personSaved.setName("John Doe");
        personSaved.setPhone("11991855119");
        personSaved.setCreatedAt(LocalDateTime.now());

        // Configuração dos Mocks
        when(repository.existsByEmail("email@teste.com")).thenReturn(false);
        when(mapper.toEntity(dtoToSave)).thenReturn(personSaved);

        // Usamos any(Person.class) para ignorar a diferença de milissegundos no createdAt
        when(repository.save(any(Person.class))).thenReturn(personSaved);
        when(mapper.toDTO(personSaved)).thenReturn(dtoSaved);

        // ACT ***************************************************************************************
        PersonDTO dtoResult = service.create(dtoToSave);

        // ASSERT ************************************************************************************
        assertNotNull(dtoResult);
        assertEquals(1L, dtoResult.getId());
        assertEquals("email@teste.com", dtoResult.getEmail());

        // Verificamos se o save foi chamado com QUALQUER objeto do tipo Person
        verify(repository).save(any(Person.class));
    }

    @Test
    void shouldUpdatePersonSuccessfully() {
        // 1. Arrange (Preparação)********************************************************
        Long id = 1L;

        // O DTO com os novos dados que o usuário enviou
        PersonDTO dtoToUpdate = new PersonDTO();
        dtoToUpdate.setEmail("novo@email.com");
        dtoToUpdate.setName("John Updated");

        // A pessoa como ela está HOJE no banco de dados
        Person personInDatabase = new Person();
        personInDatabase.setId(id);
        personInDatabase.setEmail("antigo@email.com");
        personInDatabase.setName("John Old");

        // A pessoa após a atualização (simulação do resultado final)
        Person personUpdated = new Person();
        personUpdated.setId(id);
        personUpdated.setEmail("novo@email.com");
        personUpdated.setName("John Updated");

        // O DTO que será devolvido pela API
        PersonDTO dtoFromSaved = new PersonDTO();
        dtoFromSaved.setId(id);
        dtoFromSaved.setEmail("novo@email.com");
        dtoFromSaved.setName("John Updated");

        // Configurando os comportamentos (Mocks)
        when(repository.findById(id)).thenReturn(Optional.of(personInDatabase));

        // Como o e-mail mudou, o Service vai checar se o novo e-mail já existe
        when(repository.existsByEmail("novo@email.com")).thenReturn(false);

        // O save retorna a entidade atualizada
        when(repository.save(any(Person.class))).thenReturn(personUpdated);

        // A conversão final para DTO
        when(mapper.toDTO(personUpdated)).thenReturn(dtoFromSaved);

        // 2. Act (Ação)******************************************************************
        PersonDTO result = service.update(id, dtoToUpdate);

        // 3. Assert (Verificação)********************************************************
        assertNotNull(result);
        assertEquals("novo@email.com", result.getEmail());
        assertEquals("John Updated", result.getName());

        // Verificações de comportamento importantes:
        verify(repository).findById(id);
        verify(mapper).updateEntityFromDto(dtoToUpdate, personInDatabase); // Garante que o mapper foi chamado
        verify(repository).save(any(Person.class));
    }

	@Test
	void shouldDeletePerson(){
		// 1. Arrange (Preparação)********************************************************
		Long id = 1L;
		// 2. Act (Ação)******************************************************************
        service.delete(id);
		// 3. Assert (Verificação)********************************************************		
        verify(repository).deleteById(id);
        // Garante que o repositório não foi chamado para mais NADA após o delete
        verifyNoMoreInteractions(repository);
	}

	@Test
	void shouldReturnAllPersons(){
        // 1. Arrange
        // Criamos o objeto de paginação (página 0, tamanho 10)
        Pageable pageable = PageRequest.of(0, 10);

        // Criamos uma entidade de exemplo
        Person person = new Person();
        person.setId(1L);
        person.setName("John Doe");

        // Criamos o DTO de exemplo
        PersonDTO personDTO = new PersonDTO();
        personDTO.setId(1L);
        personDTO.setName("John Doe");

        // IMPORTANTE: Criamos a "Página Fake" que o repositório retornaria
        List<Person> personList = List.of(person);
        Page<Person> personPage = new PageImpl<>(personList, pageable, 1);

        // Configurando os Mocks
        when(repository.findAll(pageable)).thenReturn(personPage);
        when(mapper.toDTO(person)).thenReturn(personDTO);

        // 2. Act
        Page<PersonDTO> result = service.findAll(pageable);

        // 3. Assert
        assertNotNull(result);
        assertEquals(1, result.getTotalElements()); // Total de itens na página
        assertEquals(1, result.getContent().size()); // Tamanho da lista interna
        assertEquals("John Doe", result.getContent().getFirst().getName());

        verify(repository).findAll(pageable);
        verify(mapper).toDTO(any(Person.class));
    }

	@Test
    void shouldReturnPersonById() {
        // 1. Arrange
        Long id = 1L;

        Person personFromDatabase = new Person();
        personFromDatabase.setId(id);
        personFromDatabase.setEmail("john.doe@email.com");
        personFromDatabase.setName("John Doe");

        PersonDTO dtoFromMapper = new PersonDTO();
        dtoFromMapper.setId(id);
        dtoFromMapper.setEmail("john.doe@email.com");
        dtoFromMapper.setName("John Doe");

        // Ensinando os Mocks
        when(repository.findById(id)).thenReturn(Optional.of(personFromDatabase));
        when(mapper.toDTO(personFromDatabase)).thenReturn(dtoFromMapper);

        // 2. Act
        PersonDTO result = service.findById(id);

        // 3. Assert
        assertNotNull(result, "O resultado não deveria ser nulo");
        assertEquals(id, result.getId());
        assertEquals("john.doe@email.com", result.getEmail());

        // Verificação de comportamento: Garante que o repository foi consultado
        verify(repository).findById(id);
    }

    @Test
    void shouldThrowExceptionWhenEmailAlreadyExists() {
        // Arrange
        PersonDTO dto = new PersonDTO();
        dto.setEmail("jaexiste@teste.com");

        when(repository.existsByEmail("jaexiste@teste.com")).thenReturn(true);

        // Act & Assert
        BusinessException ex = assertThrows(BusinessException.class, () -> service.create(dto));
        assertEquals("Email already exists", ex.getMessage());
        
        // Verificação de segurança: garante que o save nunca foi chamado
        verify(repository, never()).save(any());
    }

    @Test
    void shouldThrowExceptionWhenPersonNotFoundOnUpdate() {
        // Arrange
        Long id = 99L;
        when(repository.findById(id)).thenReturn(Optional.empty());

        // Act & Assert
        BusinessException ex = assertThrows(BusinessException.class, () -> service.update(id, new PersonDTO()));
        assertEquals("Person not found", ex.getMessage());
    }

    @Test
    void shouldThrowExceptionWhenUpdatingToExistingEmail() {
        // Arrange
        Long id = 1L;
        PersonDTO dtoToSave = new PersonDTO();
        dtoToSave.setEmail("novo@email.com");

        Person personInDb = new Person();
        personInDb.setId(id);
        personInDb.setEmail("antigo@email.com"); // E-mail atual é diferente do novo

        when(repository.findById(id)).thenReturn(Optional.of(personInDb));
        when(repository.existsByEmail("novo@email.com")).thenReturn(true);

        // Act & Assert
        BusinessException ex = assertThrows(BusinessException.class, () -> service.update(id, dtoToSave));
        assertEquals("Email already exists", ex.getMessage());
    }

    @Test
    void shouldThrowExceptionWhenPersonNotFound() {
        // Arrange
        Long id = 99L;
        when(repository.findById(id)).thenReturn(Optional.empty());

        // Act & Assert
        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class, () -> service.findById(id));
        assertEquals("Person not found", ex.getMessage());
    }
	
}
