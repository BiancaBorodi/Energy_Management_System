package com.example.usermanagement.controllers;

import com.example.usermanagement.dtos.UserDetailsDTO;
import com.example.usermanagement.services.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/users")
@Validated
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @Operation(summary = "Get all users", description = "Returns a list of all users available in the database")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved users")
    @GetMapping
    public ResponseEntity<List<UserDetailsDTO>> getUsers() {
        return ResponseEntity.ok(userService.findAllUsers());
    }

    @Operation(summary = "Create a new user", description = "Creates a user in the database and returns the generated UUID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "User created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input data")
    })
    @PostMapping
    public ResponseEntity<UUID> createUser(@Valid @RequestBody UserDetailsDTO user) {
        UUID id = userService.createUser(user);
        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(id)
                .toUri();
        return ResponseEntity.created(location).body(id);
    }

    @Operation(summary = "Get user by ID", description = "Fetches details of a specific user by their UUID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "User found"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    @GetMapping("/{id}")
    public ResponseEntity<UserDetailsDTO> getUser(
            @Parameter(description = "The UUID of the user to be fetched") @PathVariable UUID id) {
        return ResponseEntity.ok(userService.findUserById(id));
    }

    @Operation(summary = "Delete user", description = "Removes a user from the database by their ID")
    @ApiResponse(responseCode = "204", description = "User deleted successfully")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable UUID id) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Update user", description = "Updates the details of an existing user")
    @PutMapping("/{id}")
    public ResponseEntity<UserDetailsDTO> updateUser(
            @PathVariable UUID id,
            @Valid @RequestBody UserDetailsDTO userDetailsDTO) {

        if (!id.equals(userDetailsDTO.getId())) {
            return ResponseEntity.badRequest().build();
        }

        UserDetailsDTO updatedUser = userService.updateUser(id, userDetailsDTO);
        return ResponseEntity.ok(updatedUser);
    }
}