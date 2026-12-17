package com.peoplemanager.peopleapi.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.peoplemanager.peopleapi.component.SendEmailProducer;
import com.peoplemanager.peopleapi.dto.email.SendEmailDTO;
import com.peoplemanager.peopleapi.dto.user.CreateUserDTO;
import com.peoplemanager.peopleapi.entity.ResetPasswordToken;
import com.peoplemanager.peopleapi.entity.User;
import com.peoplemanager.peopleapi.exception.BusinessException;
import com.peoplemanager.peopleapi.exception.ResourceNotFoundException;
import com.peoplemanager.peopleapi.mapper.EmailMapper;
import com.peoplemanager.peopleapi.mapper.UserMapper;
import com.peoplemanager.peopleapi.repository.ResetPasswordTokenRepository;
import com.peoplemanager.peopleapi.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.Optional;

@Service
public class ResetPasswordService {

    public static final long FIFTEEN_MINUTES_ON_MILLIS = 1000L * 60 * 15;

    private final SendEmailProducer sendEmailProducer;
    private final EmailMapper emailMapper;
    private final UserRepository userRepository;
    private final UserService userService;
    private final ResetPasswordTokenRepository resetPasswordTokenRepository;
    private final CipherIdService cipherIdService;
    private final UserMapper userMapper;
    private final ObjectMapper objectMapper;

    public ResetPasswordService(UserRepository repository, PasswordEncoder passwordEncoder, AuthTokenService authTokenService, SendEmailProducer eventProducer, SendEmailProducer sendEmailProducer, EmailMapper emailMapper, ResetPasswordTokenRepository resetPasswordTokenRepository, JwtService jwtService, UserService userService, UserMapper userMapper, ObjectMapper objectMapper) {
        this.resetPasswordTokenRepository = resetPasswordTokenRepository;
        this.sendEmailProducer = sendEmailProducer;
        this.emailMapper = emailMapper;
        this.userRepository = repository;
        this.userService = userService;
        this.userMapper = userMapper;
        this.objectMapper = objectMapper;
        this.cipherIdService = new CipherIdService(CipherIdService.STRONG_KEY_32);
    }

    public void resetPassword(String username) {
        Optional<User> user = userRepository.findByUsername(username);
        if (user.isEmpty()) {
            throw new ResourceNotFoundException("User not found");
        }

        String token = this.createToken(user.get(), FIFTEEN_MINUTES_ON_MILLIS).getToken();

        sendPasswordEmail(user.get(), token);
    }

    @Transactional
    public void updatePassword(String token, String newPassword) {
        ResetPasswordToken resetToken = resetPasswordTokenRepository.findByToken(token);

        if (resetToken == null) {
            throw new ResourceNotFoundException("Invalid or expired token");
        }

        if (resetToken.getExpiration().before(new Date())) {
            throw new ResourceNotFoundException("Token has expired");
        }

        String decryptedUsername = cipherIdService.decrypt(token);
        User user = resetToken.getUser();
        User userToken = userRepository.findByUsername(decryptedUsername).orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (!userToken.getUsername().equals(decryptedUsername)) {
            throw new BusinessException("Not authorized to update password for this user");
        }

        CreateUserDTO dto = userMapper.toCreateUserDTO(user);
        dto.setPassword(newPassword);

        userService.update(userToken.getId(), dto);
        resetPasswordTokenRepository.deleteByUserId(user.getId());
    }

    @Transactional
    public ResetPasswordToken createToken(User user, Long timeToExpireMillis) {

        resetPasswordTokenRepository.deleteByUserId(user.getId());

        ResetPasswordToken token = new ResetPasswordToken();
        token.setUser(user);
        token.setToken(generateToken(user.getUsername()));
        token.setExpiration(new Date(System.currentTimeMillis() + timeToExpireMillis));

        return resetPasswordTokenRepository.save(token);
    }

    private void sendPasswordEmail(User user, String token) {

        SendEmailDTO dto = emailMapper.toSendEmailDTO(user, token);
        sendEmailProducer.createSendEmailProducer(dto);
    }

    private String generateToken(String username) {
        return cipherIdService.encrypt(username);
    }

    private boolean validateUserName(String username, String token) {
        String decryptedUsername = cipherIdService.decrypt(token);
        return decryptedUsername.equals(username);
    }

}
