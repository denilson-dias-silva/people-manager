package com.peoplemanager.peopleapi.service.impl;

import com.peoplemanager.peopleapi.dto.google.*;
import com.peoplemanager.peopleapi.service.GoogleContactsService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service("googleContactsMockService")
public class GoogleContactsMockServiceImpl implements GoogleContactsService {

    @Override
    public List<GooglePersonDTO> fetchGoogleContacts() {
        // Contato 1: Com 2 telefones
        GooglePersonDTO contact1 = new GooglePersonDTO();
        contact1.setResourceName("people/c1001");

        GoogleNameDTO name1 = new GoogleNameDTO();
        name1.setGivenName("Carlos");
        name1.setFamilyName("Eduardo");
        contact1.setNames(List.of(name1));

        GoogleEmailDTO email1 = new GoogleEmailDTO();
        email1.setValue("carlos.eduardo@gmail.com");
        contact1.setEmailAddresses(List.of(email1));

        GooglePhoneDTO phone1 = new GooglePhoneDTO();
        phone1.setValue("+55 11 99999-1111");
        phone1.setType("MOBILE");

        GooglePhoneDTO phone2 = new GooglePhoneDTO();
        phone2.setValue("+55 11 3333-2222");
        phone2.setType("WORK");

        contact1.setPhoneNumbers(List.of(phone1, phone2));

        // Contato 2: Com 1 telefone
        GooglePersonDTO contact2 = new GooglePersonDTO();
        contact2.setResourceName("people/c1002");

        GoogleNameDTO name2 = new GoogleNameDTO();
        name2.setGivenName("Ana");
        name2.setFamilyName("Paula");
        contact2.setNames(List.of(name2));

        GoogleEmailDTO email2 = new GoogleEmailDTO();
        email2.setValue("ana.paula@gmail.com");
        contact2.setEmailAddresses(List.of(email2));

        GooglePhoneDTO phone3 = new GooglePhoneDTO();
        phone3.setValue("+55 11 98888-3333");
        phone3.setType("MOBILE");

        contact2.setPhoneNumbers(List.of(phone3));

        return List.of(contact1, contact2);
    }
}