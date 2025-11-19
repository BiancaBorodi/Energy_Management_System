package com.example.usermanagement.dtos.builders;

import com.example.usermanagement.dtos.UserDetailsDTO;
import com.example.usermanagement.entities.User;

public class UserBuilder {

    private UserBuilder() {
    }

    public static UserDetailsDTO toUserDetailsDTO(User user) {
        return new UserDetailsDTO(
                user.getId(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                user.getBirthday()
        );
    }

    public static User toEntity(UserDetailsDTO userDetailsDTO) {
        User user = new User();
        user.setFirstName(userDetailsDTO.getFirstName());
        user.setLastName(userDetailsDTO.getLastName());
        user.setEmail(userDetailsDTO.getEmail());
        user.setBirthday(userDetailsDTO.getBirthday());
        return user;
    }
}