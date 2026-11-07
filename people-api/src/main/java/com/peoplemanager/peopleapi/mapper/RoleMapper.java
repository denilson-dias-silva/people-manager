package com.peoplemanager.peopleapi.mapper;

import com.peoplemanager.peopleapi.dto.user.RoleDTO;
import com.peoplemanager.peopleapi.entity.Role;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface RoleMapper {

    Role toEntity(RoleDTO dto);
    RoleDTO toDTO(Role role);
    void updateEntityFromDto(RoleDTO dto, @MappingTarget Role entity);
}