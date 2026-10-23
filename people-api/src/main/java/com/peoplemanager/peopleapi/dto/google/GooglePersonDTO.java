package com.peoplemanager.peopleapi.dto.google;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class GooglePersonDTO {
    private String resourceName; // Mapeia para google_id
    private List<GoogleNameDTO> names;
    private List<GoogleEmailDTO> emailAddresses;
    private List<GooglePhoneDTO> phoneNumbers;
}