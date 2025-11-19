package com.example.authservice.dtos.builders;

import com.example.authservice.dtos.AuthUserDTO;
import com.example.authservice.dtos.FullRegisterDTO;
import com.example.authservice.entities.AuthUser;

import java.util.UUID;

public class AuthUserBuilder {

    private AuthUserBuilder() {}

    public static AuthUserDTO toAuthUserDTO(AuthUser authUser) {
        return new AuthUserDTO(
                authUser.getId(),
                authUser.getUsername(),
                authUser.getRole(),
                authUser.getUserId()
        );
    }

    public static AuthUser toEntity(FullRegisterDTO registerDTO, UUID userId) {
        AuthUser authUser = new AuthUser();
        authUser.setUsername(registerDTO.getUsername());
        authUser.setRole(registerDTO.getRole());
        authUser.setUserId(userId);
        return authUser;
    }
}