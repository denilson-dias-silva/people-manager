package com.peoplemanager.peopleapi.dto;

import lombok.*;

import java.util.Set;

@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserDTO {

    private Long id;
    private String username;
    private Boolean enabled;
    private Set<String> roles;

}