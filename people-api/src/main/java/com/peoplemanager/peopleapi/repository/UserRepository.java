package com.peoplemanager.peopleapi.repository;

import com.peoplemanager.peopleapi.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    boolean existsByUsername(String username);
    Optional<User> findByUsername(String username);
    Page<User> findByNameContainingIgnoreCase(String name, Pageable pageable);
    Page<User> findDistinctByRoles_Name(String roleName, Pageable pageable);

}