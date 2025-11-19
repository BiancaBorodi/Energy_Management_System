package com.example.authservice.controllers;

import com.example.authservice.dtos.AuthUserDTO;
import com.example.authservice.dtos.FullRegisterDTO;
import com.example.authservice.dtos.LoginDTO;
import com.example.authservice.dtos.LoginResponseDTO;
import com.example.authservice.services.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/auth")
@Validated
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @Operation(summary = "Register User", description = "Registers a new user (Client or Admin). Orchestrates creation in User Service. (Admin Only)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "User created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input or duplicate username/email")
    })
    @PostMapping("/register")
    public ResponseEntity<AuthUserDTO> registerUser(@Valid @RequestBody FullRegisterDTO registerDTO) {
        AuthUserDTO authUserDTO = authService.register(registerDTO);
        return new ResponseEntity<>(authUserDTO, HttpStatus.CREATED);
    }

    @Operation(summary = "Login", description = "Authenticates a user and returns a JWT token.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Login successful, token returned"),
            @ApiResponse(responseCode = "401", description = "Invalid credentials")
    })
    @PostMapping("/login")
    public ResponseEntity<LoginResponseDTO> loginUser(@Valid @RequestBody LoginDTO loginDTO) {
        LoginResponseDTO loginResponse = authService.login(loginDTO);
        return ResponseEntity.ok(loginResponse);
    }

    @Operation(summary = "Get Auth User by User ID", description = "Retrieves authentication details (role, username) for a specific User ID.")
    @GetMapping("/user/{userId}")
    public ResponseEntity<AuthUserDTO> getAuthUserByUserId(
            @Parameter(description = "The UUID of the user") @PathVariable UUID userId) {
        return ResponseEntity.ok(authService.findByUserId(userId));
    }

    @Operation(summary = "Delete Auth User", description = "Deletes authentication credentials. Used by Cascade Filter.")
    @DeleteMapping("/user/{userId}")
    public ResponseEntity<Void> deleteAuthUserByUserId(@PathVariable UUID userId) {
        authService.deleteByUserId(userId);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Get All Auth Users", description = "Retrieves all authentication records. Used to fetch roles for the User Table. (Admin Only)")
    @GetMapping("/all")
    public ResponseEntity<List<AuthUserDTO>> getAllAuthUsers() {
        return ResponseEntity.ok(authService.findAllAuthUsers());
    }
}