package com.example.usermanagement.services;

import com.example.usermanagement.config.RabbitConfig;
import com.example.usermanagement.dtos.UserDetailsDTO;
import com.example.usermanagement.dtos.builders.UserBuilder;
import com.example.usermanagement.entities.User;
import com.example.usermanagement.handlers.exceptions.model.ResourceNotFoundException;
import com.example.usermanagement.repositories.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class UserService {
    private static final Logger LOGGER = LoggerFactory.getLogger(UserService.class);
    private final UserRepository userRepository;
    private final RabbitTemplate rabbitTemplate;

    @Autowired
    public UserService(UserRepository userRepository, RabbitTemplate rabbitTemplate) {
        this.userRepository = userRepository;
        this.rabbitTemplate = rabbitTemplate;
    }

    public List<UserDetailsDTO> findAllUsers() {
        List<User> userList = userRepository.findAll();
        return userList.stream().map(UserBuilder::toUserDetailsDTO).collect(Collectors.toList());
    }

    public UserDetailsDTO findUserById(UUID id) {
        Optional<User> userOptional = userRepository.findById(id);
        if (!userOptional.isPresent()) {
            LOGGER.error("User with id {} was not found in db", id);
            throw new ResourceNotFoundException(User.class.getSimpleName() + " with id: " + id);
        }
        return UserBuilder.toUserDetailsDTO(userOptional.get());
    }

    public UUID createUser(UserDetailsDTO userDTO) {
        if (userRepository.existsByEmail(userDTO.getEmail())) {
            throw new DataIntegrityViolationException("Email " + userDTO.getEmail() + " already exists.");
        }

        User user = UserBuilder.toEntity(userDTO);
        user = userRepository.save(user);
        LOGGER.debug("User with id {} was inserted in db", user.getId());

        try {
            rabbitTemplate.convertAndSend(RabbitConfig.EXCHANGE_NAME, "user.created", user.getId());
            LOGGER.info("Published user.created event for User ID: {}", user.getId());
        } catch (Exception e) {
            LOGGER.error("Failed to publish user creation event", e);
        }

        return user.getId();
    }

    public void deleteUser(UUID id) {
        Optional<User> userFound = userRepository.findById(id);
        if (!userFound.isPresent()) {
            LOGGER.error("User with id {} was not found in db", id);
            throw new ResourceNotFoundException(User.class.getSimpleName() + " with id: " + id);
        }
        userRepository.deleteById(id);
        LOGGER.debug("User with id {} was deleted from db", id);

        try {
            rabbitTemplate.convertAndSend(RabbitConfig.EXCHANGE_NAME, "user.deleted", id);
            LOGGER.info("Published user.deleted event for User ID: {}", id);
        } catch (Exception e) {
            LOGGER.error("Failed to publish user deletion event", e);
        }
    }

    public UserDetailsDTO updateUser(UUID id, UserDetailsDTO userDTO) {
        Optional<User> userOptional = userRepository.findById(id);
        if (!userOptional.isPresent()) {
            LOGGER.error("User with id {} was not found in db", id);
            throw new ResourceNotFoundException(User.class.getSimpleName() + " with id: " + id);
        }

        Optional<User> existingUserWithSameEmail = userRepository.findByEmail(userDTO.getEmail());
        if (existingUserWithSameEmail.isPresent() && !existingUserWithSameEmail.get().getId().equals(id)) {
            throw new DataIntegrityViolationException("Email " + userDTO.getEmail() + " already exists.");
        }

        User updatedUser = UserBuilder.toEntity(userDTO);
        updatedUser.setId(id);

        updatedUser = userRepository.save(updatedUser);
        LOGGER.debug("User with id {} was updated in db", id);
        return UserBuilder.toUserDetailsDTO(updatedUser);
    }
}