package com.example.devicemanagement.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.UUID;

public class DeviceDetailsDTO {

    private UUID id;

    @NotBlank(message = "Device name is required")
    private String name;

    @NotNull(message = "Maximum consumption is required")
    @Positive(message = "Maximum consumption must be positive")
    private Double maximumConsumption;

    private UUID userId;

    public DeviceDetailsDTO() {}

    public DeviceDetailsDTO(String name, Double maximumConsumption, UUID userId) {
        this.name = name;
        this.maximumConsumption = maximumConsumption;
        this.userId = userId;
    }

    public DeviceDetailsDTO(UUID id, String name, Double maximumConsumption, UUID userId) {
        this.id = id;
        this.name = name;
        this.maximumConsumption = maximumConsumption;
        this.userId = userId;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Double getMaximumConsumption() { return maximumConsumption; }
    public void setMaximumConsumption(Double maximumConsumption) { this.maximumConsumption = maximumConsumption; }

    public UUID getUserId() { return userId; }
    public void setUserId(UUID userId) { this.userId = userId; }
}