package com.example.monitoringservice.repositories;

import com.example.monitoringservice.entities.HourlyConsumption;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ConsumptionRepository extends JpaRepository<HourlyConsumption, Long> {
    List<HourlyConsumption> findByDeviceId(UUID deviceId);
    Optional<HourlyConsumption> findByDeviceIdAndTimestamp(UUID deviceId, long timestamp);
}