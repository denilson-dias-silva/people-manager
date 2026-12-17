package com.peoplemanager.peopleapi.repository;

import com.peoplemanager.peopleapi.entity.ResetPasswordToken;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ResetPasswordTokenRepository extends JpaRepository<ResetPasswordToken, Long> {

    @Transactional
    void deleteByUserId(Long userId);
    ResetPasswordToken findByToken(String token);

}