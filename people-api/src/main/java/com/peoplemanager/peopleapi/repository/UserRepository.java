package com.peoplemanager.peopleapi.repository;

import com.peoplemanager.peopleapi.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {

    boolean existsByUsername(String username);

}