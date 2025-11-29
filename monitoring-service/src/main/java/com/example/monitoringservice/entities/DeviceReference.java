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

    public DeviceReference() {}
    public DeviceReference(UUID deviceId) { this.deviceId = deviceId; }

    public UUID getDeviceId() { return deviceId; }
    public void setDeviceId(UUID deviceId) { this.deviceId = deviceId; }
}