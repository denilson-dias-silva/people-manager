package com.peoplemanager.peopleapi.mapper;

import com.peoplemanager.peopleapi.dto.contacts.ContactDTO;
import com.peoplemanager.peopleapi.dto.google.GoogleContactDTO;
import com.peoplemanager.peopleapi.entity.Contact;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface ContactsMapper {

    Contact toEntity(GoogleContactDTO dto);
    GoogleContactDTO toDTO(Contact contact);
    
    @Mapping(target = "phones", ignore = true)
    void updateEntityFromDto(ContactDTO dto, @MappingTarget Contact entity);
    void updateEntityFromDto(GoogleContactDTO dto, @MappingTarget Contact entity);

}
