package com.peoplemanager.peopleapi.dto.google;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class GoogleNameDTO {
    private String givenName;  // Primeiro Nome
    private String familyName; // Sobrenome
    private String displayName;
}