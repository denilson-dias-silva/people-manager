package com.peoplemanager.peopleapi.service.impl;

import com.peoplemanager.peopleapi.dto.google.GooglePersonDTO;
import com.peoplemanager.peopleapi.dto.google.GoogleResponseDTO;
import com.peoplemanager.peopleapi.service.GoogleContactsService;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;

@Service
public class GoogleContactsServiceImpl implements GoogleContactsService {
    private final RestTemplate restTemplate = new RestTemplate();

    @Override
    public List<GooglePersonDTO> fetchGoogleContacts(String accessToken) {
        String url = "https://people.googleapis.com/v1/people/me/connections"
                + "?personFields=names,emailAddresses,phoneNumbers";

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(accessToken);
        HttpEntity<Void> entity = new HttpEntity<>(headers);

        try {
            ResponseEntity<GoogleResponseDTO> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    entity,
                    GoogleResponseDTO.class
            );

            GoogleResponseDTO body = response.getBody();
            return body != null && body.getConnections() != null
                    ? body.getConnections()
                    : List.of();
        } catch (Exception e) {
            throw new RuntimeException("Erro ao sincronizar contatos do Google: " + e.getMessage(), e);
        }
    }
}
