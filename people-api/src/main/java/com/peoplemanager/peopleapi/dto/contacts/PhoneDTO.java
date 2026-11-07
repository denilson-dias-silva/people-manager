package com.peoplemanager.peopleapi.dto.contacts;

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
