package com.example.monitoringservice.services;

import com.example.monitoringservice.config.RabbitConfig;
import com.example.monitoringservice.dtos.DeviceDTO;
import com.example.monitoringservice.entities.DeviceReference;
import com.example.monitoringservice.repositories.DeviceReferenceRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class DeviceSyncListener {

    private static final Logger LOGGER = LoggerFactory.getLogger(DeviceSyncListener.class);
    private final DeviceReferenceRepository deviceRepository;
    private final ObjectMapper objectMapper;

    public DeviceSyncListener(DeviceReferenceRepository deviceRepository, ObjectMapper objectMapper) {
        this.deviceRepository = deviceRepository;
        this.objectMapper = objectMapper;
    }

    /**
     * Listens for Device Synchronization events (Created, Updated, Deleted).
     * Accepts raw org.springframework.amqp.core.Message to bypass automatic JSON conversion errors.
     */
    @RabbitListener(queues = RabbitConfig.QUEUE_DEVICE_SYNC, containerFactory = "mySimpleFactory")
    public void syncDevice(org.springframework.amqp.core.Message message) {
        String routingKey = message.getMessageProperties().getReceivedRoutingKey();
        String jsonBody = new String(message.getBody());

        LOGGER.info("Monitoring Service Received Sync: {} Payload: {}", routingKey, jsonBody);

        try {
            if ("device.created".equals(routingKey) || "device.updated".equals(routingKey)) {

                DeviceDTO deviceDTO = objectMapper.readValue(jsonBody, DeviceDTO.class);

                DeviceReference ref = new DeviceReference(
                        deviceDTO.getId(),
                        deviceDTO.getUserId(),
                        deviceDTO.getMaximumConsumption()
                );

                deviceRepository.save(ref);

                LOGGER.info("Synced: Device {} updated in Monitoring DB. Max Consumption: {}",
                        deviceDTO.getId(), deviceDTO.getMaximumConsumption());
            }
            else if ("device.deleted".equals(routingKey)) {
                String idString = jsonBody.replace("\"", "");

                try {
                    UUID deviceId = UUID.fromString(idString);
                    if (deviceRepository.existsById(deviceId)) {
                        deviceRepository.deleteById(deviceId);
                        LOGGER.info("Synced: Device {} removed from Monitoring DB.", deviceId);
                    } else {
                        LOGGER.warn("Synced: Attempted to delete unknown device {}", deviceId);
                    }
                } catch (IllegalArgumentException e) {
                    LOGGER.error("Invalid UUID format for deletion: {}", idString);
                }
            }
        } catch (Exception e) {
            LOGGER.error("Error processing device sync message", e);
        }
    }
}