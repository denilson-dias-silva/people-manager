package com.peoplemanager.peopleapi.service;

import com.peoplemanager.peopleapi.dto.user.RoleDTO;
import com.peoplemanager.peopleapi.entity.Role;
import com.peoplemanager.peopleapi.exception.BusinessException;
import com.peoplemanager.peopleapi.exception.ResourceNotFoundException;
import com.peoplemanager.peopleapi.mapper.RoleMapper;
import com.peoplemanager.peopleapi.repository.RoleRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RoleService {

    private final RoleRepository repository;
    private final RoleMapper mapper;

    public RoleService(RoleRepository repository, RoleMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    public List<RoleDTO> findAll() {
        return repository.findAll()
                .stream()
                .map(mapper::toDTO)
                .toList();
    }

    public RoleDTO findById(Long id){
        Role role = repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Role not found"));
        return mapper.toDTO(role);
    }

    public RoleDTO create(RoleDTO dto) {
        if (repository.existsByName(dto.getName())) {
            throw new BusinessException("Role already exists");
        }

        return mapper.toDTO(repository.save(mapper.toEntity(dto)));
    }

    public RoleDTO update(Long id, RoleDTO dto) {

        Role role = repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Role not found"));

        if (!role.getName().equals(dto.getName()) && repository.existsByName(dto.getName())) {
            throw new BusinessException("Role already exists");
        }

        mapper.updateEntityFromDto(dto, role);
        Role updated = repository.save(role);

        return mapper.toDTO(updated);
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }
}