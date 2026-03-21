package com.peoplemanager.peopleapi.controller;

import com.peoplemanager.peopleapi.dto.PersonDTO;
import com.peoplemanager.peopleapi.dto.RoleDTO;
import com.peoplemanager.peopleapi.dto.UserDTO;
import com.peoplemanager.peopleapi.service.RoleService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/roles")
public class RoleController {

    private final RoleService service;

    public RoleController(RoleService service) {
        this.service = service;
    }

    @GetMapping
    public List<RoleDTO> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public RoleDTO findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PutMapping("/{id}")
    public ResponseEntity<RoleDTO> update(@PathVariable Long id, @RequestBody @Valid RoleDTO dto) {
        return ResponseEntity.ok(service.update(id, dto));
    }

    @PostMapping
    public RoleDTO create(@RequestBody @Valid RoleDTO dto) {
        return service.create(dto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}