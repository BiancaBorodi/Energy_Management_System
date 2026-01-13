package com.example.monitoringservice.dtos;

import java.util.UUID;

public class DeviceDTO {
    private UUID id;
    private UUID userId;
    private Double maximumConsumption;

    public DeviceDTO() {}

    public DeviceDTO(UUID id, UUID userId, Double maximumConsumption) {
        this.id = id;
        this.userId = userId;
        this.maximumConsumption = maximumConsumption;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public UUID getUserId() { return userId; }
    public void setUserId(UUID userId) { this.userId = userId; }

    public Double getMaximumConsumption() { return maximumConsumption; }
    public void setMaximumConsumption(Double maximumConsumption) { this.maximumConsumption = maximumConsumption; }
}