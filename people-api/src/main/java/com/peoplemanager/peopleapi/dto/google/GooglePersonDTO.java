package com.peoplemanager.peopleapi.dto.google;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class GooglePersonDTO {
    private String resourceName; // Mapeia para google_id
    private List<GoogleNameDTO> names;
    private List<GoogleEmailDTO> emailAddresses;
    private List<GooglePhoneDTO> phoneNumbers;
}