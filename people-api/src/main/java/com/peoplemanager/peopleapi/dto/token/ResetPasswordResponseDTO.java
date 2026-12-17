package com.peoplemanager.peopleapi.dto.token;

import com.peoplemanager.peopleapi.dto.user.UserResponseDTO;

public record ResetPasswordResponseDTO(String accessToken, UserResponseDTO user) {}
