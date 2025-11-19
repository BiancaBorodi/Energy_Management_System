package com.example.authservice.handlers.exceptions.model;

import org.springframework.http.HttpStatus;
import java.util.ArrayList;

public class InvalidCredentialsException extends CustomException {

    private static final String MESSAGE = "Invalid credentials!";
    private static final HttpStatus httpStatus = HttpStatus.UNAUTHORIZED; // 401

    public InvalidCredentialsException(String resource) {
        super(MESSAGE, httpStatus, resource, new ArrayList<>());
    }
}