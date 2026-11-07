package com.peoplemanager.peopleapi.service;

import com.peoplemanager.peopleapi.dto.contacts.PersonDTO;
import com.peoplemanager.peopleapi.entity.Person;
import com.peoplemanager.peopleapi.exception.BusinessException;
import com.peoplemanager.peopleapi.exception.ResourceNotFoundException;
import com.peoplemanager.peopleapi.mapper.PersonMapper;
import com.peoplemanager.peopleapi.repository.PersonRepository;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;

@Service
public class PersonService {

    private final PersonRepository repository;
    private final PersonMapper mapper;

    public PersonService(PersonRepository repository, PersonMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    // 🔍 Buscar todos
    public Page<PersonDTO> findAll(Pageable pageable) {
        return repository.findAll(pageable).map(mapper::toDTO);
    }

    // 🔍 Buscar por ID
    public PersonDTO findById(Long id) {
        Person person = repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Person not found"));

        return mapper.toDTO(person);
    }

    // ➕ Criar
    public PersonDTO create(PersonDTO dto) {

        if (repository.existsByEmail(dto.getEmail())) {
            throw new BusinessException("Email already exists");
        }

        Person person = mapper.toEntity(dto);
        person.setCreatedAt(LocalDateTime.now());

        Person saved = repository.save(person);

        return mapper.toDTO(saved);
    }

    // 🔄 Atualizar
    public PersonDTO update(Long id, PersonDTO dto) {

        Person person = repository.findById(id).orElseThrow(() -> new BusinessException("Person not found"));

        if (!person.getEmail().equals(dto.getEmail()) && repository.existsByEmail(dto.getEmail())) {
            throw new BusinessException("Email already exists");
        }

        // 🔥 Aqui está a mágica do MapStruct
        mapper.updateEntityFromDto(dto, person);

        Person updated = repository.save(person);

        return mapper.toDTO(updated);
    }

    // ❌ Deletar
    public void delete(Long id) {
        repository.deleteById(id);
    }
}