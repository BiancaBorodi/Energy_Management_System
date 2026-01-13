package com.example.authservice.services;

import com.example.authservice.dtos.*;
import com.example.authservice.dtos.builders.AuthUserBuilder;
import com.example.authservice.entities.AuthUser;
import com.example.authservice.handlers.exceptions.model.InvalidCredentialsException;
import com.example.authservice.handlers.exceptions.model.ResourceNotFoundException;
import com.example.authservice.repositories.AuthUserRepository;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

import java.util.UUID;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AuthService {

    private static final Logger LOGGER = LoggerFactory.getLogger(AuthService.class);
    private final AuthUserRepository authUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final WebClient.Builder webClientBuilder;
    private final String userServiceUrl;

    private final JwtService jwtService;

    @Autowired
    public AuthService(AuthUserRepository authUserRepository,
                       PasswordEncoder passwordEncoder,
                       WebClient.Builder webClientBuilder,
                       @Value("${service.user-management.url}") String userServiceUrl,
                       JwtService jwtService) {
        this.authUserRepository = authUserRepository;
        this.passwordEncoder = passwordEncoder;
        this.webClientBuilder = webClientBuilder;
        this.userServiceUrl = userServiceUrl + "/users";
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthUserDTO register(FullRegisterDTO registerDTO) {
        if (authUserRepository.existsByUsername(registerDTO.getUsername())) {
            throw new DataIntegrityViolationException("Username '" + registerDTO.getUsername() + "' is already taken!");
        }

        UserCreationRequestDTO userRequest = new UserCreationRequestDTO(
                registerDTO.getFirstName(),
                registerDTO.getLastName(),
                registerDTO.getEmail(),
                registerDTO.getBirthday()
        );

        UUID newUserId;
        try {
            LOGGER.debug("Calling user-management service to create user...");
            newUserId = webClientBuilder.build()
                    .post()
                    .uri(userServiceUrl)
                    .body(Mono.just(userRequest), UserCreationRequestDTO.class)
                    .retrieve()
                    .bodyToMono(UUID.class)
                    .block();

            if (newUserId == null) {
                throw new RuntimeException("Failed to create user, user-management service returned null ID");
            }
            LOGGER.debug("User-management service created user with ID: {}", newUserId);

        } catch (WebClientResponseException e) {
            LOGGER.error("Error from user-management service: {} - {}", e.getStatusCode(), e.getResponseBodyAsString());
            throw new DataIntegrityViolationException("Failed to create user: " + e.getResponseBodyAsString());
        } catch (Exception e) {
            LOGGER.error("Failed to call user-management service", e);
            throw new RuntimeException("User service is unreachable. Please try again later.");
        }

        AuthUser authUser = AuthUserBuilder.toEntity(registerDTO, newUserId);
        authUser.setPassword(passwordEncoder.encode(registerDTO.getPassword()));

        AuthUser savedUser = authUserRepository.save(authUser);
        LOGGER.debug("Credentials created for user with id: {}", savedUser.getId());
        return AuthUserBuilder.toAuthUserDTO(savedUser);
    }

    public LoginResponseDTO login(LoginDTO loginDTO) {
        AuthUser authUser = authUserRepository.findByUsername(loginDTO.getUsername())
                .orElseThrow(() -> new InvalidCredentialsException("Invalid username or password"));

        if (!passwordEncoder.matches(loginDTO.getPassword(), authUser.getPassword())) {
            LOGGER.warn("Login attempt failed for user: {} (Incorrect password)", loginDTO.getUsername());
            throw new InvalidCredentialsException("Invalid username or password");
        }

        String token = jwtService.generateToken(authUser);

        LOGGER.info("Login successful for user: {}", loginDTO.getUsername());

        return new LoginResponseDTO(token, authUser.getUsername(), authUser.getRole(), authUser.getUserId());
    }

    public AuthUserDTO findByUserId(UUID userId) {
        AuthUser authUser = authUserRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("AuthUser with user ID: " + userId));
        return AuthUserBuilder.toAuthUserDTO(authUser);
    }

    @Transactional
    public void deleteByUserId(UUID userId) {
        if (!authUserRepository.existsByUserId(userId)) {
            LOGGER.warn("No auth entry found to delete for user ID: {}", userId);
            return;
        }
        authUserRepository.deleteByUserId(userId);
        LOGGER.debug("Auth entry deleted for user ID: {}", userId);
    }

    public List<AuthUserDTO> findAllAuthUsers() {
        return authUserRepository.findAll()
                .stream()
                .map(AuthUserBuilder::toAuthUserDTO)
                .collect(Collectors.toList());
    }
}