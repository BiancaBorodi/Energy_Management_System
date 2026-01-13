package com.example.monitoringservice.services;

import com.example.monitoringservice.dtos.MeasurementDTO;
import com.example.monitoringservice.dtos.NotificationDTO;
import com.example.monitoringservice.entities.DeviceReference;
import com.example.monitoringservice.entities.HourlyConsumption;
import com.example.monitoringservice.repositories.ConsumptionRepository;
import com.example.monitoringservice.repositories.DeviceReferenceRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class MonitoringService {

    private static final Logger LOGGER = LoggerFactory.getLogger(MonitoringService.class);

    private final ConsumptionRepository consumptionRepository;
    private final DeviceReferenceRepository deviceReferenceRepository;
    private final RabbitTemplate rabbitTemplate;
    private final ObjectMapper objectMapper;
    private final Map<UUID, Long> alertsSent = new ConcurrentHashMap<>();

    public MonitoringService(ConsumptionRepository consumptionRepository,
                             DeviceReferenceRepository deviceReferenceRepository,
                             RabbitTemplate rabbitTemplate,
                             ObjectMapper objectMapper) {
        this.consumptionRepository = consumptionRepository;
        this.deviceReferenceRepository = deviceReferenceRepository;
        this.rabbitTemplate = rabbitTemplate;
        this.objectMapper = objectMapper;
    }

    @RabbitListener(queues = "sensor-queue", containerFactory = "mySimpleFactory")
    public void consumeMessage(Message message) {
        try {
            String jsonBody = new String(message.getBody());
            MeasurementDTO measurement = objectMapper.readValue(jsonBody, MeasurementDTO.class);

            long hourTimestamp = (measurement.getTimestamp() / 3600000) * 3600000;

            Optional<HourlyConsumption> existing = consumptionRepository.findByDeviceIdAndTimestamp(
                    measurement.getDeviceId(), hourTimestamp);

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

            checkAndAlertOverconsumption(measurement);

        } catch (Exception e) {
            LOGGER.error("Error processing sensor message", e);
        }
    }

    private void checkAndAlertOverconsumption(MeasurementDTO measurement) {
        LocalDateTime measureTime = LocalDateTime.ofInstant(
                Instant.ofEpochMilli(measurement.getTimestamp()),
                ZoneId.systemDefault()
        );
        LocalDateTime now = LocalDateTime.now();

        boolean isSameYear = measureTime.getYear() == now.getYear();
        boolean isSameDay = measureTime.getDayOfYear() == now.getDayOfYear();
        boolean isSameHour = measureTime.getHour() == now.getHour();

        if (!isSameYear || !isSameDay || !isSameHour) {
            return;
        }

        Optional<DeviceReference> deviceRefOpt = deviceReferenceRepository.findById(measurement.getDeviceId());

        if (deviceRefOpt.isPresent()) {
            DeviceReference ref = deviceRefOpt.get();

            if (measurement.getMeasurementValue() > ref.getMaxConsumption()) {

                long currentHourKey = measurement.getTimestamp() / 3600000;

                LOGGER.warn("⚠️ ALERT: Overconsumption detected for device {}", ref.getDeviceId());

                String alertMsg = "Device " + ref.getDeviceId() + " exceeded limit! Value: "
                        + String.format("%.2f", measurement.getMeasurementValue())
                        + " (Max: " + ref.getMaxConsumption() + ")";

                NotificationDTO notification = new NotificationDTO(ref.getUserId(), alertMsg);

                try {
                    String jsonNotification = objectMapper.writeValueAsString(notification);

                    Message message = new Message(
                            jsonNotification.getBytes(),
                            new MessageProperties()
                    );

                    rabbitTemplate.send("notification-queue", message);
                } catch (Exception e) {
                    LOGGER.error("Failed to send alert", e);
                }
            }
        }
    }

    public List<HourlyConsumption> getConsumptionForDevice(UUID deviceId) {
        return consumptionRepository.findByDeviceId(deviceId);
    }
}