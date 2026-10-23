package com.peoplemanager.peopleapi.repository;

import com.peoplemanager.peopleapi.entity.Contact;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ContactRepository extends JpaRepository<Contact, Long> {

    // Busca o contato pelo ID único do Google para saber se já existe no banco
    Optional<Contact> findByGoogleId(String googleId);

    // Busca alternativa por e-mail, caso o googleId venha nulo em algum caso específico
    Optional<Contact> findByEmail(String email);

    // Verifica se já existe um contato cadastrado com o googleId
    boolean existsByGoogleId(String googleId);

}
