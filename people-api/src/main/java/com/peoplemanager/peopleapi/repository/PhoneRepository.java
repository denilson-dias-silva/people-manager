package com.peoplemanager.peopleapi.repository;

import com.peoplemanager.peopleapi.entity.Phone;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PhoneRepository extends JpaRepository<Phone, Long> {

    // Busca todos os telefones vinculados a um determinado contato
    List<Phone> findByContactId(Long contactId);

    // Remove todos os telefones de um contato (útil na re-sincronização completa)
    void deleteByContactId(Long contactId);

}
