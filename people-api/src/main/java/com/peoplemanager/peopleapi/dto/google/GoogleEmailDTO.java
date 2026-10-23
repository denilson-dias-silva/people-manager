package com.peoplemanager.peopleapi.dto.google;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class GoogleEmailDTO {
    private String value;
    private String type;
}