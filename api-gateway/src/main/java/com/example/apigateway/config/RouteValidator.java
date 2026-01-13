package com.example.apigateway.config;

import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.function.Predicate;

@Component
public class RouteValidator {

    public static final List<String> publicApiEndpoints = List.of(
            "/auth/login",

            "/swagger-ui.html",
            "/swagger-ui",
            "/v3/api-docs",
            "/webjars",
            "/swagger-resources",

            "/ws"
    );

    public Predicate<ServerHttpRequest> isSecured =
            request -> publicApiEndpoints
                    .stream()
                    .noneMatch(uri -> request.getURI().getPath().contains(uri));
}