package com.peoplemanager.peopleapi.dto;

import com.peoplemanager.peopleapi.entity.Contact;
import lombok.*;

@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PhoneDTO {

    private Long id;
    private String phoneNumber;
    private String phoneType;

}
