package com.example.devicemanagement.services;

import com.example.devicemanagement.config.RabbitConfig;
import com.example.devicemanagement.dtos.DeviceDTO;
import com.example.devicemanagement.dtos.DeviceDetailsDTO;
import com.example.devicemanagement.dtos.builders.DeviceBuilder;
import com.example.devicemanagement.entities.Device;
import com.example.devicemanagement.handlers.exceptions.model.ResourceNotFoundException;
import com.example.devicemanagement.repositories.DeviceRepository;
import com.example.devicemanagement.repositories.ValidUserRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class DeviceService {
    private static final Logger LOGGER = LoggerFactory.getLogger(DeviceService.class);
    private final DeviceRepository deviceRepository;
    private final ValidUserRepository validUserRepository;
    private final RabbitTemplate rabbitTemplate;
    private final ObjectMapper objectMapper;

    @Autowired
    public DeviceService(DeviceRepository deviceRepository,
                         ValidUserRepository validUserRepository,
                         RabbitTemplate rabbitTemplate,
                         ObjectMapper objectMapper) {
        this.deviceRepository = deviceRepository;
        this.validUserRepository = validUserRepository;
        this.rabbitTemplate = rabbitTemplate;
        this.objectMapper = objectMapper;
    }

    public List<DeviceDTO> findAllDevices() {
        List<Device> deviceList = deviceRepository.findAll();
        return deviceList.stream()
                .map(DeviceBuilder::toDeviceDTO)
                .collect(Collectors.toList());
    }

    public DeviceDetailsDTO findDeviceById(UUID id) {
        Optional<Device> deviceOptional = deviceRepository.findById(id);
        if (!deviceOptional.isPresent()) {
            LOGGER.error("Device with id {} was not found in db", id);
            throw new ResourceNotFoundException(Device.class.getSimpleName() + " with id: " + id);
        }
        return DeviceBuilder.toDeviceDetailsDTO(deviceOptional.get());
    }

    public List<DeviceDTO> findDevicesByUser(UUID userId) {
        List<Device> deviceList = deviceRepository.findByUserId(userId);
        return deviceList.stream()
                .map(DeviceBuilder::toDeviceDTO)
                .collect(Collectors.toList());
    }

    public List<DeviceDTO> findUnassignedDevices() {
        List<Device> deviceList = deviceRepository.findByUserIdIsNull();
        return deviceList.stream()
                .map(DeviceBuilder::toDeviceDTO)
                .collect(Collectors.toList());
    }

    public UUID createDevice(DeviceDetailsDTO deviceDTO) {
        if (deviceRepository.existsByName(deviceDTO.getName())) {
            throw new RuntimeException("Device name already exists");
        }

        Device device = DeviceBuilder.toEntity(deviceDTO);
        device = deviceRepository.save(device);
        LOGGER.debug("Device with id {} was inserted in db", device.getId());

        sendSyncMessage("device.created", DeviceBuilder.toDeviceDTO(device));

        return device.getId();
    }

    public void deleteDevice(UUID id) {
        Optional<Device> deviceFound = deviceRepository.findById(id);
        if (!deviceFound.isPresent()) {
            LOGGER.error("Device with id {} was not found in db", id);
            throw new ResourceNotFoundException(Device.class.getSimpleName() + " with id: " + id);
        }
        deviceRepository.deleteById(id);
        LOGGER.debug("Device with id {} was deleted from db", id);

        try {
            Message message = new Message(id.toString().getBytes(), new MessageProperties());
            rabbitTemplate.send(RabbitConfig.EXCHANGE_NAME, "device.deleted", message);
            LOGGER.info("Published device.deleted event for Device ID: {}", id);
        } catch (Exception e) {
            LOGGER.error("Failed to publish device deletion event", e);
        }
    }

    public DeviceDetailsDTO updateDevice(UUID id, DeviceDetailsDTO deviceDTO) {
        Optional<Device> deviceOptional = deviceRepository.findById(id);
        if (!deviceOptional.isPresent()) {
            LOGGER.error("Device with id {} was not found in db", id);
            throw new ResourceNotFoundException(Device.class.getSimpleName() + " with id: " + id);
        }

        Device existingDevice = deviceOptional.get();
        existingDevice.setName(deviceDTO.getName());
        existingDevice.setMaximumConsumption(deviceDTO.getMaximumConsumption());

        Device savedDevice = deviceRepository.save(existingDevice);
        LOGGER.debug("Device with id {} was updated in db", id);

        sendSyncMessage("device.updated", DeviceBuilder.toDeviceDTO(savedDevice));

        return DeviceBuilder.toDeviceDetailsDTO(savedDevice);
    }

    private void sendSyncMessage(String routingKey, DeviceDTO dto) {
        try {
            String jsonPayload = objectMapper.writeValueAsString(dto);

            Message message = new Message(jsonPayload.getBytes(), new MessageProperties());

            rabbitTemplate.send(RabbitConfig.EXCHANGE_NAME, routingKey, message);

            LOGGER.info("Published {} event (Raw JSON) for Device ID: {}", routingKey, dto.getId());
        } catch (JsonProcessingException e) {
            LOGGER.error("Failed to serialize device DTO for sync", e);
        } catch (Exception e) {
            LOGGER.error("Failed to publish {} event", routingKey, e);
        }
    }

    public DeviceDetailsDTO assignDeviceToUser(UUID deviceId, UUID userId) {
        if (!validUserRepository.existsById(userId)) {
            LOGGER.warn("Attempted to assign device to unknown User ID: {}", userId);
            throw new ResourceNotFoundException("User (synced) with id: " + userId);
        }

        Optional<Device> deviceOptional = deviceRepository.findById(deviceId);
        if (!deviceOptional.isPresent()) {
            LOGGER.error("Device with id {} was not found in db", deviceId);
            throw new ResourceNotFoundException(Device.class.getSimpleName() + " with id: " + deviceId);
        }

        Device device = deviceOptional.get();
        device.setUserId(userId);

        Device savedDevice = deviceRepository.save(device);
        LOGGER.debug("Device with id {} was assigned to user {}", deviceId, userId);

        sendSyncMessage("device.updated", DeviceBuilder.toDeviceDTO(savedDevice));

        return DeviceBuilder.toDeviceDetailsDTO(savedDevice);
    }

    public DeviceDetailsDTO unassignDevice(UUID deviceId) {
        Optional<Device> deviceOptional = deviceRepository.findById(deviceId);
        if (!deviceOptional.isPresent()) {
            LOGGER.error("Device with id {} was not found in db", deviceId);
            throw new ResourceNotFoundException(Device.class.getSimpleName() + " with id: " + deviceId);
        }

        Device device = deviceOptional.get();
        device.setUserId(null);

        Device savedDevice = deviceRepository.save(device);
        LOGGER.debug("Device with id {} was unassigned", deviceId);

        sendSyncMessage("device.updated", DeviceBuilder.toDeviceDTO(savedDevice));

        return DeviceBuilder.toDeviceDetailsDTO(savedDevice);
    }

    public DeviceDetailsDTO patchDevice(UUID id, Map<String, Object> updates) {
        Optional<Device> deviceOptional = deviceRepository.findById(id);
        if (!deviceOptional.isPresent()) {
            LOGGER.error("Device with id {} was not found in db", id);
            throw new ResourceNotFoundException(Device.class.getSimpleName() + " with id: " + id);
        }

        Device existingDevice = deviceOptional.get();

        updates.forEach((key, value) -> {
            switch (key) {
                case "name":
                    if (value instanceof String) {
                        existingDevice.setName((String) value);
                    }
                    break;
                case "maximumConsumption":
                    if (value instanceof Double) {
                        existingDevice.setMaximumConsumption((Double) value);
                    } else if (value instanceof Integer) {
                        existingDevice.setMaximumConsumption(((Integer) value).doubleValue());
                    } else if (value instanceof String) {
                        try {
                            existingDevice.setMaximumConsumption(Double.parseDouble((String) value));
                        } catch (NumberFormatException e) {
                            throw new IllegalArgumentException("Maximum consumption must be a valid number");
                        }
                    }
                    break;
                case "userId":
                    if (value instanceof String) {
                        try {
                            existingDevice.setUserId(UUID.fromString((String) value));
                        } catch (IllegalArgumentException e) {
                            throw new IllegalArgumentException("User ID must be a valid UUID");
                        }
                    } else if (value == null) {
                        existingDevice.setUserId(null);
                    }
                    break;
                default:
                    break;
            }
        });

        Device savedDevice = deviceRepository.save(existingDevice);
        LOGGER.debug("Device with id {} was patched in db", id);

        sendSyncMessage("device.updated", DeviceBuilder.toDeviceDTO(savedDevice));

        return DeviceBuilder.toDeviceDetailsDTO(savedDevice);
    }
}