package com.peoplemanager.peopleapi.service;

import com.peoplemanager.peopleapi.dto.contacts.ContactDTO;
import com.peoplemanager.peopleapi.dto.contacts.PhoneDTO;
import com.peoplemanager.peopleapi.dto.google.GooglePersonDTO;
import com.peoplemanager.peopleapi.entity.Contact;
import com.peoplemanager.peopleapi.entity.Phone;
import com.peoplemanager.peopleapi.entity.User;
import com.peoplemanager.peopleapi.repository.ContactRepository;
import com.peoplemanager.peopleapi.repository.UserRepository;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ContactService {

    private final ContactRepository contactRepository;
    private final UserRepository userRepository;
    private final GoogleContactsService googleContactsService;

    // Injeção explícita do Mock via Qualifier no construtor
    public ContactService(
            ContactRepository contactRepository, UserRepository userRepository,
            @Qualifier("googleContactsMockService") GoogleContactsService googleContactsService) {
        this.contactRepository = contactRepository;
        this.userRepository = userRepository;
        this.googleContactsService = googleContactsService;
    }

    @Transactional
    public List<ContactDTO> syncContacts(String username) {
        List<GooglePersonDTO> googleContacts = googleContactsService.fetchGoogleContacts();

        User user = userRepository.findByUsername(username).orElseThrow();

        for (GooglePersonDTO gPerson : googleContacts) {
            // Lógica de Upsert: Busca por googleId ou instancia um novo registro
            Contact contact = contactRepository.findByGoogleId(gPerson.getResourceName())
                    .orElseGet(() -> Contact.builder()
                            .user(user)
                            .googleId(gPerson.getResourceName())
                            .build());

            // Mapeia nomes
            if (gPerson.getNames() != null && !gPerson.getNames().isEmpty()) {
                contact.setFirstName(gPerson.getNames().get(0).getGivenName());
                contact.setLastName(gPerson.getNames().get(0).getFamilyName());
            }

            // Mapeia e-mail
            if (gPerson.getEmailAddresses() != null && !gPerson.getEmailAddresses().isEmpty()) {
                contact.setEmail(gPerson.getEmailAddresses().get(0).getValue());
            }

            // Atualiza telefones (limpa os existentes e reconecta os novos)
            contact.getPhones().clear();
            if (gPerson.getPhoneNumbers() != null) {
                gPerson.getPhoneNumbers().forEach(gPhone -> {
                    Phone phone = Phone.builder()
                            .phoneNumber(gPhone.getValue())
                            .phoneType(gPhone.getType() != null ? gPhone.getType().toUpperCase() : "MOBILE")
                            .build();
                    contact.addPhone(phone); // Helper method da entidade
                });
            }

            contactRepository.save(contact);
        }

        return findAllContacts();
    }

    @Transactional(readOnly = true)
    public List<ContactDTO> findAllContacts() {
        return contactRepository.findAll().stream()
                .map(this::convertToDTO)
                .toList();
    }

    private ContactDTO convertToDTO(Contact contact) {
        List<PhoneDTO> phoneDTOs = contact.getPhones().stream()
                .map(p -> PhoneDTO.builder()
                        .id(p.getId())
                        .phoneNumber(p.getPhoneNumber())
                        .phoneType(p.getPhoneType())
                        .build())
                .toList();

        return ContactDTO.builder()
                .id(contact.getId())
                .googleId(contact.getGoogleId())
                .firstName(contact.getFirstName())
                .lastName(contact.getLastName())
                .createdAt(contact.getCreatedAt())
                .updatedAt(contact.getUpdatedAt())
                .email(contact.getEmail())
                .phones(phoneDTOs)
                .build();
    }
}