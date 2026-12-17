package com.peoplemanager.peopleapi.mapper;

import com.peoplemanager.peopleapi.dto.user.CreateUserDTO;
import com.peoplemanager.peopleapi.dto.user.UserDTO;
import com.peoplemanager.peopleapi.entity.Role;
import com.peoplemanager.peopleapi.entity.User;
import com.peoplemanager.peopleapi.enums.UserStatus;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.Set;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring")
public interface UserMapper {

    @Mapping(target = "roles", ignore = true) // tratamos manualmente
    User toEntity(CreateUserDTO dto);

    @Mapping(target = "roleIds", expression = "java(mapRoleIds(user.getRoles()))")
    @Mapping(target = "password", ignore = true)
    CreateUserDTO toCreateUserDTO(User user);

    @Mapping(target = "roles", expression = "java(mapRoles(user))")
    @Mapping(target = "status", expression = "java(mapStatus(user.getStatus()))")
    UserDTO toDTO(User user);

    default Set<Long> mapRoleIds(Set<Role> roles) {
        return roles == null ? null : roles.stream()
                .map(Role::getId)
                .collect(Collectors.toSet());
    }

    default String mapStatus(Integer status) {
        return status == null ? null : UserStatus.findById(status).name();
    }

    default Set<String> mapRoles(User user) {
        return user.getRoles()
                .stream()
                .map(Role::getName)
                .collect(Collectors.toSet());
    }
}