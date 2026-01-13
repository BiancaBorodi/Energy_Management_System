package com.example.authservice.dtos;

import com.example.authservice.entities.Role;
import java.util.UUID;

public class LoginResponseDTO {

    private String token;
    private String username;
    private Role role;
    private UUID userId;

    public LoginResponseDTO(String token, String username, Role role, UUID userId) {
        this.token = token;
        this.username = username;
        this.role = role;
        this.userId = userId;
    }

    public String getToken() { return token; }
    public String getUsername() { return username; }
    public Role getRole() { return role; }
    public UUID getUserId() { return userId; }
}