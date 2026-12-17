package com.peoplemanager.peopleapi.controller;

import com.peoplemanager.peopleapi.dto.user.CreateUserDTO;
import com.peoplemanager.peopleapi.dto.user.UserDTO;
import com.peoplemanager.peopleapi.service.UserService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService service;

    public UserController(UserService service) {
        this.service = service;
    }

    @PostMapping
    @PreAuthorize("hasAuthority('CREATE_USER')")
    public UserDTO create(@RequestBody @Valid CreateUserDTO dto) {
        return service.create(dto);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('UPDATE_USER')")
    public UserDTO update(@PathVariable Long id, @RequestBody @Valid CreateUserDTO dto) {
        return service.update(id, dto);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('DELETE_USER')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    @PreAuthorize("hasAuthority('READ_USER')")
    public Page<UserDTO> findAll(
            @PageableDefault(size = 5, sort = "id", direction = Sort.Direction.ASC)
            Pageable pageable
    ) {
        return service.findAll(pageable);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('READ_USER')")
    public UserDTO findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @GetMapping("/name/{name}")
    @PreAuthorize("hasAuthority('READ_USER')")
    public Page<UserDTO> findByName(@PathVariable String name, Pageable pageable) {
        return service.findByName(name, pageable);
    }

    @GetMapping("/role/{roleName}")
    @PreAuthorize("hasAuthority('READ_USER')")
    public Page<UserDTO> findByRole(@PathVariable String roleName, Pageable pageable) {
        return service.findByRole(roleName, pageable);
    }

}