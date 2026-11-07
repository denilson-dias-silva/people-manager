package com.peoplemanager.peopleapi.dto.login;

import com.peoplemanager.peopleapi.dto.user.UserResponseDTO;

public record LoginResponseDTO(String accessToken, UserResponseDTO user) {}