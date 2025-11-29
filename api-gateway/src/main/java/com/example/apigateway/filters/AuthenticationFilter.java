package com.example.apigateway.filters;

import com.example.apigateway.config.RouteValidator;
import com.example.apigateway.services.JwtService;
import io.jsonwebtoken.Claims;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Objects;

@Component
public class AuthenticationFilter implements GlobalFilter, Ordered {

    private static final Logger LOGGER = LoggerFactory.getLogger(AuthenticationFilter.class);
    private final RouteValidator validator;
    private final JwtService jwtService;

    public AuthenticationFilter(RouteValidator validator, JwtService jwtService) {
        this.validator = validator;
        this.jwtService = jwtService;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();

        if (validator.isSecured.test(request)) {
            LOGGER.info("Securing request to: {}", request.getURI());

            if (!request.getHeaders().containsKey(HttpHeaders.AUTHORIZATION)) {
                LOGGER.warn("Missing Authorization header");
                return this.onError(exchange, "Missing Authorization header", HttpStatus.UNAUTHORIZED);
            }

            String authHeader = Objects.requireNonNull(request.getHeaders().get(HttpHeaders.AUTHORIZATION)).get(0);

            if (!authHeader.startsWith("Bearer ")) {
                LOGGER.warn("Authorization header is not a Bearer token");
                return this.onError(exchange, "Authorization header is not a Bearer token", HttpStatus.UNAUTHORIZED);
            }

            String token = authHeader.substring(7);

            if (!jwtService.isTokenValid(token)) {
                LOGGER.warn("Invalid JWT token");
                return this.onError(exchange, "Invalid JWT token", HttpStatus.UNAUTHORIZED);
            }

            Claims claims = jwtService.extractAllClaims(token);
            String roles = claims.get("roles", String.class);
            String userId = claims.get("userId", String.class);

            if (!isRoleAuthorized(request, roles)) {
                LOGGER.warn("User does not have permission for this resource. Role: {}", roles);
                return this.onError(exchange, "Forbidden: You do not have the right role", HttpStatus.FORBIDDEN);
            }

            ServerHttpRequest modifiedRequest = request.mutate()
                    .header("X-User-Id", userId)
                    .header("X-User-Roles", roles)
                    .build();

            return chain.filter(exchange.mutate().request(modifiedRequest).build());
        }

        LOGGER.info("Request is public, skipping security: {}", request.getURI());
        return chain.filter(exchange);
    }

    private Mono<Void> onError(ServerWebExchange exchange, String err, HttpStatus httpStatus) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(httpStatus);
        return response.setComplete();
    }

    private boolean isRoleAuthorized(ServerHttpRequest request, String roles) {
        String path = request.getURI().getPath();
        String method = request.getMethod().name();

        List<String> userRoles = List.of(roles.split(","));

        if (userRoles.contains("ROLE_ADMIN")) {
            return true;
        }

        if (userRoles.contains("ROLE_CLIENT")) {
            if (path.equals("/devices/my-devices") && method.equals("GET")) {
                return true;
            }
            if (path.startsWith("/monitoring/") && method.equals("GET")) {
                return true;
            }
            if (path.startsWith("/users/") && method.equals("GET")) {
                return false;
            }
        }
        return false;
    }

    @Override
    public int getOrder() {
        return -2;
    }
}