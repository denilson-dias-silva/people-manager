package com.peoplemanager.peopleapi.dto.google;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class GooglePhoneDTO {
    private String value; // Número do telefone
    private String type;  // Ex: "mobile", "home", "work"
}