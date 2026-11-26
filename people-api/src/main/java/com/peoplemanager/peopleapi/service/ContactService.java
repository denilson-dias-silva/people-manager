package com.peoplemanager.peopleapi.service;

import com.peoplemanager.peopleapi.dto.contacts.ContactDTO;
import com.peoplemanager.peopleapi.dto.contacts.PhoneDTO;
import com.peoplemanager.peopleapi.dto.google.GoogleContactDTO;
import com.peoplemanager.peopleapi.dto.google.GoogleNameDTO;
import com.peoplemanager.peopleapi.dto.google.GooglePersonDTO;
import com.peoplemanager.peopleapi.entity.Contact;
import com.peoplemanager.peopleapi.entity.Phone;
import com.peoplemanager.peopleapi.entity.User;
import com.peoplemanager.peopleapi.exception.BusinessException;
import com.peoplemanager.peopleapi.mapper.ContactsMapper;
import com.peoplemanager.peopleapi.repository.ContactRepository;
import com.peoplemanager.peopleapi.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class ContactService {
    private static final Logger log = LoggerFactory.getLogger(ContactService.class);

    private final ContactRepository contactRepository;
    private final UserRepository userRepository;
    private final GoogleContactsService googleContactsService;
    private final ContactsMapper mapper;

    public ContactService(
            ContactRepository contactRepository,
            UserRepository userRepository,
            GoogleContactsService googleContactsService,
            ContactsMapper mapper) {
        this.contactRepository = contactRepository;
        this.userRepository = userRepository;
        this.googleContactsService = googleContactsService;
        this.mapper = mapper;
    }

    @Transactional
    public Page<ContactDTO> syncContacts(String username, Pageable pageable, String googleAccessToken) {
        List<GooglePersonDTO> googleContacts = googleContactsService.fetchGoogleContacts(googleAccessToken);

        User user = userRepository.findByUsername(username).orElseThrow();

        for (GooglePersonDTO gPerson : googleContacts) {
            GoogleNameDTO googleName = gPerson.getNames() != null && !gPerson.getNames().isEmpty()
                    ? gPerson.getNames().get(0)
                    : null;
            String firstName = googleName != null ? googleName.getGivenName() : null;

            if (firstName == null || firstName.isBlank()) {
                log.warn("Contato do Google ignorado: resourceName={} não possui first_name obrigatório",
                        gPerson.getResourceName());
                continue;
            }

            // Lógica de Upsert: Busca por googleId ou instancia um novo registro
            Contact contact = contactRepository.findByGoogleId(gPerson.getResourceName())
                    .orElseGet(() -> Contact.builder()
                            .user(user)
                            .googleId(gPerson.getResourceName())
                            .build());

            // Mapeia nomes
            contact.setFirstName(firstName);
            contact.setLastName(googleName.getFamilyName());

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

        return findAllContacts(pageable);
    }

    @Transactional(readOnly = true)
    public Page<ContactDTO> findAllContacts(Pageable pageable) {
        //User user = userRepository.findByUsername(username).orElseThrow();
        return contactRepository.findAll(pageable)
                .map(this::convertToDTO);
    }

    public void delete(Long id) {
        contactRepository.deleteById(id);
    }

    @Transactional
    public GoogleContactDTO update(Long id, ContactDTO dto) {
        Contact contact  = contactRepository.findById(id).orElseThrow(() -> new BusinessException("Contact not found"));

        if (!contact.getGoogleId().equals(dto.getGoogleId()) && contactRepository.existsByGoogleId(dto.getGoogleId())) {
            throw new BusinessException("Contact already exists");
        }

        mapper.updateEntityFromDto(dto, contact);
        updatePhones(contact, dto.getPhones());
        Contact updated = contactRepository.save(contact);

        return mapper.toDTO(updated);
    }

    private void updatePhones(Contact contact, List<PhoneDTO> phoneDTOs) {
        Map<Long, Phone> existingPhones = new HashMap<>();
        for (Phone phone : contact.getPhones()) {
            if (phone.getId() != null) {
                existingPhones.put(phone.getId(), phone);
            }
        }

        Set<Phone> phonesToKeep = new HashSet<>();
        if (phoneDTOs != null) {
            for (PhoneDTO phoneDTO : phoneDTOs) {
                Phone phone;
                if (phoneDTO.getId() == null) {
                    phone = Phone.builder().build();
                } else {
                    phone = existingPhones.get(phoneDTO.getId());
                    if (phone == null) {
                        throw new BusinessException("Phone not found for contact");
                    }
                }

                phone.setPhoneNumber(phoneDTO.getPhoneNumber());
                phone.setPhoneType(phoneDTO.getPhoneType());
                contact.addPhone(phone);
                phonesToKeep.add(phone);
            }
        }

        contact.getPhones().retainAll(phonesToKeep);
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