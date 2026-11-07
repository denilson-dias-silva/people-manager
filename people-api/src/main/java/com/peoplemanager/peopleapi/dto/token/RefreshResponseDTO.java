package com.peoplemanager.peopleapi.dto.token;

import com.peoplemanager.peopleapi.dto.user.UserResponseDTO;

public record RefreshResponseDTO(String accessToken, UserResponseDTO user) {}
