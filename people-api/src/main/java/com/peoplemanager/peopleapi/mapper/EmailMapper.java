package com.peoplemanager.peopleapi.mapper;

import com.peoplemanager.peopleapi.dto.email.SendEmailDTO;
import com.peoplemanager.peopleapi.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface EmailMapper {

    @Mapping(source = "user.email", target = "email")
    @Mapping(source = "user.username", target = "username")
    @Mapping(source = "user.name", target = "name")
    @Mapping(source = "token", target = "token")
    SendEmailDTO toSendEmailDTO(User user, String token);
}