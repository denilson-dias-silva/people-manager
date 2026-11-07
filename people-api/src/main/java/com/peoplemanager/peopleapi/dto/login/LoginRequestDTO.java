package com.peoplemanager.peopleapi.dto.login;

import lombok.*;

@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class LoginRequestDTO{
    private String username;
    private String password;
    private String machineId;
}
