package com.example.monitoringservice.repositories;

import com.example.monitoringservice.entities.DeviceReference;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface DeviceReferenceRepository extends JpaRepository<DeviceReference, UUID> {
}