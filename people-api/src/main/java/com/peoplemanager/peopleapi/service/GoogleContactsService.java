package com.peoplemanager.peopleapi.service;

import com.peoplemanager.peopleapi.dto.google.GooglePersonDTO;

import java.util.List;

public interface GoogleContactsService {
    List<GooglePersonDTO> fetchGoogleContacts(String accessToken);
}
