package com.peoplemanager.peopleapi.mapper;

import com.peoplemanager.peopleapi.dto.contacts.PersonDTO;
import com.peoplemanager.peopleapi.entity.Person;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface PersonMapper {

    Person toEntity(PersonDTO dto);
    PersonDTO toDTO(Person entity);
    void updateEntityFromDto(PersonDTO dto, @MappingTarget Person entity);
}