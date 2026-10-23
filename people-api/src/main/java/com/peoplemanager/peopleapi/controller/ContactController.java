package com.peoplemanager.peopleapi.controller;

import com.peoplemanager.peopleapi.dto.ContactDTO;
import com.peoplemanager.peopleapi.service.ContactService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/contacts")
@RequiredArgsConstructor
@CrossOrigin(origins = "*") // Permite chamadas do React (ajuste a origem conforme seu ambiente)
public class ContactController {

    private final ContactService contactService;

    @GetMapping
    public ResponseEntity<List<ContactDTO>> getAllContacts() {
        List<ContactDTO> contacts = contactService.findAllContacts();
        return ResponseEntity.ok(contacts);
    }

    @PostMapping("/sync")
    public ResponseEntity<List<ContactDTO>> syncContacts() {
        List<ContactDTO> updatedContacts = contactService.syncContacts();
        return ResponseEntity.ok(updatedContacts);
    }

}
