package com.peoplemanager.peopleapi.service;

import com.peoplemanager.peopleapi.dto.CreateUserDTO;
import com.peoplemanager.peopleapi.dto.UserDTO;
import com.peoplemanager.peopleapi.entity.Role;
import com.peoplemanager.peopleapi.entity.User;
import com.peoplemanager.peopleapi.exception.BusinessException;
import com.peoplemanager.peopleapi.mapper.UserMapper;
import com.peoplemanager.peopleapi.repository.RoleRepository;
import com.peoplemanager.peopleapi.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class UserService {

    private final UserRepository repository;
    private final RoleRepository roleRepository;
    private final UserMapper mapper;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository repository, RoleRepository roleRepository, UserMapper mapper, PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.roleRepository = roleRepository;
        this.mapper = mapper;
        this.passwordEncoder = passwordEncoder;
    }

    public UserDTO create(CreateUserDTO dto) {

        if (repository.existsByUsername(dto.getUsername())) {
            throw new BusinessException("Username already exists");
        }

        User user = mapper.toEntity(dto);

        Set<Role> roles = new HashSet<>(roleRepository.findAllById(dto.getRoleIds()));

        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setRoles(roles);
        user.setEnabled(true);

        User saved = repository.save(user);

        return mapper.toDTO(saved);
    }

    public UserDTO update(Long id, CreateUserDTO dto) {
        User user = repository.findById(id).orElseThrow(() -> new BusinessException("User not found"));

        if (!user.getUsername().equals(dto.getUsername()) && repository.existsByUsername(dto.getUsername())) {
            throw new BusinessException("Username already exists");
        }

        user.setUsername(dto.getUsername());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));

        Set<Role> roles = new HashSet<>(roleRepository.findAllById(dto.getRoleIds()));

        user.setRoles(roles);

        return mapper.toDTO(repository.save(user));
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }

    public List<UserDTO> findAll() {
        return repository.findAll()
                .stream()
                .map(mapper::toDTO)
                .toList();
    }

    public UserDTO findById(Long id) {
        User user = repository.findById(id).orElseThrow(() -> new BusinessException("User not found"));

        return mapper.toDTO(user);
    }

}
