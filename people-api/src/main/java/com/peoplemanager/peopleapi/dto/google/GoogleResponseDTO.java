package com.peoplemanager.peopleapi.dto.google;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class GoogleResponseDTO {
    private List<GooglePersonDTO> connections;
}