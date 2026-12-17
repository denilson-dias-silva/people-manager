package com.peoplemanager.peopleapi.service;

import com.peoplemanager.peopleapi.dto.user.CreateUserDTO;
import com.peoplemanager.peopleapi.dto.user.UserDTO;
import com.peoplemanager.peopleapi.entity.Role;
import com.peoplemanager.peopleapi.entity.User;
import com.peoplemanager.peopleapi.enums.UserStatus;
import com.peoplemanager.peopleapi.exception.BusinessException;
import com.peoplemanager.peopleapi.exception.ResourceNotFoundException;
import com.peoplemanager.peopleapi.mapper.UserMapper;
import com.peoplemanager.peopleapi.repository.RoleRepository;
import com.peoplemanager.peopleapi.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Service
public class UserService {

    private static final Logger log = LoggerFactory.getLogger(UserService.class);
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
        log.info("Criando usuário: {}", dto.getUsername());

        if (repository.existsByUsername(dto.getUsername())) {
            log.warn("Tentativa de criar usuário já existente: {}", dto.getUsername());
            throw new BusinessException("Username already exists");
        }

        User user = mapper.toEntity(dto);

        Set<Role> roles = new HashSet<>(roleRepository.findAllById(dto.getRoleIds()));

        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setRoles(roles);
        user.setStatus(UserStatus.PENDING.getId());

        User saved = repository.save(user);
        log.info("Usuário criado com sucesso: {}", user.getUsername());
        return mapper.toDTO(saved);
    }

    public UserDTO update(Long id, CreateUserDTO dto) {
        User user = repository.findById(id).orElseThrow(() -> new BusinessException("User not found"));

        if (!user.getUsername().equals(dto.getUsername()) && repository.existsByUsername(dto.getUsername())) {
            throw new BusinessException("Username already exists");
        }

        user.setUsername(dto.getUsername());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setUpdatedAt(LocalDateTime.now());

        Set<Role> roles = new HashSet<>(roleRepository.findAllById(dto.getRoleIds()));

        user.setRoles(roles);

        return mapper.toDTO(repository.save(user));
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }

    public Page<UserDTO> findAll(Pageable pageable) {
        return repository.findAll(pageable)
                .map(mapper::toDTO);
    }

    public UserDTO findById(Long id) {
        User user = repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("User not found"));

        log.info("Usuário {} localizao.", user.getUsername());
        return mapper.toDTO(user);
    }

    public Page<UserDTO> findByName(String name, Pageable pageable) {
        return repository.findByNameContainingIgnoreCase(name, pageable)
                .map(mapper::toDTO);
    }

    public Page<UserDTO> findByRole(String roleName, Pageable pageable) {
        return repository.findDistinctByRoles_Name(roleName, pageable)
                .map(mapper::toDTO);
    }

}
