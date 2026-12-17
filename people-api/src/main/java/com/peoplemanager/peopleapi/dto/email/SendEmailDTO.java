package com.peoplemanager.peopleapi.dto.email;

import com.peoplemanager.peopleapi.entity.User;
import lombok.*;

@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SendEmailDTO {

    private String email;
    private String username;
    private String name;
    private String token;

}
