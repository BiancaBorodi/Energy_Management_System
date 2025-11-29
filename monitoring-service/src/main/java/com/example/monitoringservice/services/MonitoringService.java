package com.example.monitoringservice.services;

import com.example.monitoringservice.dtos.MeasurementDTO;
import com.example.monitoringservice.entities.HourlyConsumption;
import com.example.monitoringservice.repositories.ConsumptionRepository;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class MonitoringService {

    private final ConsumptionRepository consumptionRepository;

    public MonitoringService(ConsumptionRepository consumptionRepository) {
        this.consumptionRepository = consumptionRepository;
    }

    @RabbitListener(queues = "sensor-queue")
    public void consumeMessage(MeasurementDTO measurement) {
        System.out.println("Received: " + measurement.getMeasurementValue() + " from " + measurement.getDeviceId());

        long hourTimestamp = (measurement.getTimestamp() / 3600000) * 3600000;

        Optional<HourlyConsumption> existing = consumptionRepository.findByDeviceIdAndTimestamp(measurement.getDeviceId(), hourTimestamp);

        if (existing.isPresent()) {
            HourlyConsumption consumption = existing.get();
            consumption.setTotalConsumption(consumption.getTotalConsumption() + measurement.getMeasurementValue());
            consumptionRepository.save(consumption);
        } else {
            HourlyConsumption consumption = new HourlyConsumption(
                    measurement.getDeviceId(),
                    hourTimestamp,
                    measurement.getMeasurementValue()
            );
            consumptionRepository.save(consumption);
        }
    }

    public List<HourlyConsumption> getConsumptionForDevice(UUID deviceId) {
        return consumptionRepository.findByDeviceId(deviceId);
    }
}