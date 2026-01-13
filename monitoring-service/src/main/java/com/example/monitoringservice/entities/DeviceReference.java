package com.example.monitoringservice.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.UUID;

@Entity
@Table(name = "device_references")
public class DeviceReference {
    @Id
    private UUID deviceId;

    private UUID userId;
    private double maxConsumption;

    public DeviceReference() {}

    public DeviceReference(UUID deviceId, UUID userId, double maxConsumption) {
        this.deviceId = deviceId;
        this.userId = userId;
        this.maxConsumption = maxConsumption;
    }

    public UUID getDeviceId() { return deviceId; }
    public void setDeviceId(UUID deviceId) { this.deviceId = deviceId; }

    public UUID getUserId() { return userId; }
    public void setUserId(UUID userId) { this.userId = userId; }

    public double getMaxConsumption() { return maxConsumption; }
    public void setMaxConsumption(double maxConsumption) { this.maxConsumption = maxConsumption; }
}