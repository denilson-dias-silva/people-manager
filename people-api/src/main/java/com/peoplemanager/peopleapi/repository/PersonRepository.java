package com.peoplemanager.peopleapi.repository;

import com.peoplemanager.peopleapi.entity.Person;
import org.springframework.data.jpa.repository.JpaRepository;
/* exemplos
| Metodo                 | O que faz           |
| ---------------------- | ------------------- |
| `findByEmail`          | busca por email     |
| `existsByEmail`        | verifica existência |
| `deleteByEmail`        | remove              |
| `findByNameContaining` | LIKE %name%         |
 */
public interface PersonRepository extends JpaRepository<Person, Long> {
    //Spring Data JPA, não precisa implementar, basta declarar
    boolean existsByEmail(String email);
}