package com.example.apigateway.filters;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Component
public class GlobalCascadeFilter implements GlobalFilter, Ordered {

    private static final Logger LOGGER = LoggerFactory.getLogger(GlobalCascadeFilter.class);
    private final WebClient webClient;

    public GlobalCascadeFilter() {
        this.webClient = WebClient.builder().build();
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        if (!exchange.getRequest().getMethod().equals(HttpMethod.DELETE)) {
            return chain.filter(exchange);
        }

        String path = exchange.getRequest().getPath().value();
        LOGGER.info("GLOBAL FILTER: Checking path: {}", path);

        if (!path.matches("/users/[a-fA-F0-9-]{36}")) {
            return chain.filter(exchange);
        }

        try {
            String userId = path.substring(path.lastIndexOf("/") + 1);
            UUID userUuid = UUID.fromString(userId);

            LOGGER.info("GLOBAL CASCADE FILTER: Starting cascade delete for user: {}", userUuid);

            deleteAuthCredentials(userUuid);

            String getDevicesUrl = "http://spring-demo1:8082/devices/user/" + userUuid;

            return webClient.get()
                    .uri(getDevicesUrl)
                    .retrieve()
                    .bodyToMono(List.class)
                    .flatMap(devices -> {
                        LOGGER.info("GLOBAL CASCADE FILTER: Found {} devices for user {}", devices.size(), userUuid);

                        if (devices.isEmpty()) {
                            LOGGER.info("GLOBAL CASCADE FILTER: No devices found, proceeding with user deletion");
                            return chain.filter(exchange);
                        }

                        return deleteAllDevices(devices)
                                .doOnSuccess(v -> LOGGER.info("GLOBAL CASCADE FILTER: Successfully deleted all devices for user {}", userUuid))
                                .then(chain.filter(exchange));
                    })
                    .onErrorResume(error -> {
                        LOGGER.error("GLOBAL CASCADE FILTER: Error during cascade delete for user {}: {}", userUuid, error.getClass());
                        return chain.filter(exchange);
                    });

        } catch (Exception e) {
            LOGGER.error("GLOBAL CASCADE FILTER: Exception in filter: {}", e.getMessage());
            return chain.filter(exchange);
        }
    }

    private void deleteAuthCredentials(UUID userId) {
        String deleteAuthUrl = "http://spring-demo3:8084/auth/user/" + userId;
        LOGGER.info("GLOBAL CASCADE FILTER: Firing delete request for auth credentials for user: {}", userId);

        webClient.delete()
                .uri(deleteAuthUrl)
                .retrieve()
                .toBodilessEntity()
                .subscribe(
                        success -> LOGGER.info("GLOBAL CASCADE FILTER: Successfully deleted auth for user: {}", userId),
                        error -> LOGGER.error("GLOBAL CASCADE FILTER: Failed to delete auth for user {}: {}", userId, error.getMessage())
                );
    }

    private Mono<Void> deleteAllDevices(List<Object> devices) {
        return Mono.fromRunnable(() -> {
            devices.forEach(device -> {
                try {
                    String deviceId = extractDeviceId(device);
                    if (deviceId != null) {
                        LOGGER.info("🗑GLOBAL CASCADE FILTER: Deleting device: {}", deviceId);

                        webClient.delete()
                                .uri("http://spring-demo1:8082/devices/" + deviceId)
                                .retrieve()
                                .toBodilessEntity()
                                .subscribe(
                                        success -> LOGGER.info("GLOBAL CASCADE FILTER: Successfully deleted device: {}", deviceId),
                                        error -> LOGGER.error("GLOBAL CASCADE FILTER: Failed to delete device {}: {}", deviceId, error.getMessage())
                                );
                    }
                } catch (Exception e) {
                    LOGGER.error("GLOBAL CASCADE FILTER: Error processing device: {}", e.getMessage());
                }
            });
        });
    }

    @SuppressWarnings("unchecked")
    private String extractDeviceId(Object device) {
        try {
            if (device instanceof Map) {
                Map<String, Object> deviceMap = (Map<String, Object>) device;
                Object id = deviceMap.get("id");
                if (id != null) {
                    return id.toString();
                }
            }
        } catch (Exception e) {
            LOGGER.error("GLOBAL CASCADE FILTER: Error extracting device ID: {}", e.getMessage());
        }
        return null;
    }

    @Override
    public int getOrder() {
        return -1;
    }
}