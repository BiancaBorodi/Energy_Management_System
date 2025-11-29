package com.example.monitoringservice.services;

import com.example.monitoringservice.config.RabbitConfig;
import com.example.monitoringservice.entities.DeviceReference;
import com.example.monitoringservice.repositories.DeviceReferenceRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class DeviceSyncListener {

    private static final Logger LOGGER = LoggerFactory.getLogger(DeviceSyncListener.class);
    private final DeviceReferenceRepository deviceRepository;

    public DeviceSyncListener(DeviceReferenceRepository deviceRepository) {
        this.deviceRepository = deviceRepository;
    }

    @RabbitListener(queues = RabbitConfig.QUEUE_DEVICE_SYNC)
    public void syncDevice(UUID deviceId, @Header(AmqpHeaders.RECEIVED_ROUTING_KEY) String key) {
        LOGGER.info("Monitoring Service Received Sync: {} for Device: {}", key, deviceId);

        try {
            if ("device.created".equals(key)) {
                if (!deviceRepository.existsById(deviceId)) {
                    deviceRepository.save(new DeviceReference(deviceId));
                    LOGGER.info("Synced: Device {} added to Monitoring DB.", deviceId);
                }
            } else if ("device.deleted".equals(key)) {
                if (deviceRepository.existsById(deviceId)) {
                    deviceRepository.deleteById(deviceId);
                    LOGGER.info("Synced: Device {} removed from Monitoring DB.", deviceId);
                }
            }
        } catch (Exception e) {
            LOGGER.error("Error processing device sync", e);
        }
    }
}