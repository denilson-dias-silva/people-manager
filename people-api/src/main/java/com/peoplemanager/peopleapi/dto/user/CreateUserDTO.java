package com.peoplemanager.peopleapi.dto.user;

import lombok.*;
import java.util.Set;

@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CreateUserDTO {

    private String username;
    private String password;
    private String name;
    private String email;
    private String thumbnailKey;
    private String thumbnailContentType;
    private Boolean enabled;
    private Set<Long> roleIds;

}