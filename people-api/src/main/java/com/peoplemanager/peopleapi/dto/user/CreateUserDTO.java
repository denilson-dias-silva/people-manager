package com.peoplemanager.peopleapi.dto.user;

import lombok.*;

import java.time.LocalDateTime;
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
    private Integer status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Set<Long> roleIds;

}