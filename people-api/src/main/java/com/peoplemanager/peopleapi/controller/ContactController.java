package com.peoplemanager.peopleapi.controller;

import com.peoplemanager.peopleapi.dto.contacts.ContactDTO;
import com.peoplemanager.peopleapi.dto.user.RoleDTO;
import com.peoplemanager.peopleapi.service.ContactService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/contacts")
@RequiredArgsConstructor
@CrossOrigin(origins = "*") // Permite chamadas do React (ajuste a origem conforme seu ambiente)
public class ContactController {

    private final ContactService contactService;

    @GetMapping
    public Page<ContactDTO> getAllContacts(@PageableDefault(size = 5, sort = "id", direction = Sort.Direction.ASC) Pageable pageable) {
        return contactService.findAllContacts(pageable);
    }

    @PostMapping("/sync")
    public Page<ContactDTO> syncContacts(Authentication authentication, @PageableDefault(size = 5, sort = "id", direction = Sort.Direction.ASC) Pageable pageable, @RequestHeader("X-Google-Access-Token") String googleAccessToken) {
        return contactService.syncContacts(authentication.getName(), pageable, googleAccessToken);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        contactService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}")
    public ResponseEntity<Void> update(@PathVariable Long id, @RequestBody @Valid ContactDTO dto) {
        contactService.update(id, dto);
        return ResponseEntity.noContent().build();
    }
}
