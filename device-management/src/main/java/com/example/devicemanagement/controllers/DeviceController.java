package com.example.devicemanagement.controllers;

import com.example.devicemanagement.dtos.DeviceDTO;
import com.example.devicemanagement.dtos.DeviceDetailsDTO;
import com.example.devicemanagement.services.DeviceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/devices")
@Validated
public class DeviceController {

    private final DeviceService deviceService;

    public DeviceController(DeviceService deviceService) {
        this.deviceService = deviceService;
    }

    @Operation(summary = "Get all devices", description = "Retrieves a list of all devices in the system. (Admin Only)")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved devices")
    @GetMapping
    public ResponseEntity<List<DeviceDTO>> getDevices() {
        return ResponseEntity.ok(deviceService.findAllDevices());
    }

    @Operation(summary = "Get devices by User ID", description = "Retrieves all devices assigned to a specific user ID. (Admin Only)")
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<DeviceDTO>> getDevicesByUser(
            @Parameter(description = "The UUID of the user") @PathVariable UUID userId) {
        return ResponseEntity.ok(deviceService.findDevicesByUser(userId));
    }

    @Operation(summary = "Get My Devices", description = "Retrieves devices assigned to the currently logged-in user based on the X-User-Id header. (Client Only)")
    @GetMapping("/my-devices")
    public ResponseEntity<List<DeviceDTO>> getMyDevices(
            @Parameter(description = "The UUID of the logged-in user (injected by Gateway)") @RequestHeader("X-User-Id") String userId) {
        return ResponseEntity.ok(deviceService.findDevicesByUser(UUID.fromString(userId)));
    }

    @Operation(summary = "Get unassigned devices", description = "Retrieves a list of devices that are not currently assigned to any user.")
    @GetMapping("/unassigned")
    public ResponseEntity<List<DeviceDTO>> getUnassignedDevices() {
        return ResponseEntity.ok(deviceService.findUnassignedDevices());
    }

    @Operation(summary = "Create a device", description = "Creates a new smart device in the database.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Device created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input data")
    })
    @PostMapping
    public ResponseEntity<Void> createDevice(@Valid @RequestBody DeviceDetailsDTO device) {
        UUID id = deviceService.createDevice(device);
        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(id)
                .toUri();
        return ResponseEntity.created(location).build();
    }

    @Operation(summary = "Get device by ID", description = "Fetches details of a specific device by its UUID.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Device found"),
            @ApiResponse(responseCode = "404", description = "Device not found")
    })
    @GetMapping("/{id}")
    public ResponseEntity<DeviceDetailsDTO> getDevice(@PathVariable UUID id) {
        return ResponseEntity.ok(deviceService.findDeviceById(id));
    }

    @Operation(summary = "Delete device", description = "Removes a device from the database.")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDevice(@PathVariable UUID id) {
        deviceService.deleteDevice(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Update device", description = "Updates the details of an existing device.")
    @PutMapping("/{id}")
    public ResponseEntity<DeviceDetailsDTO> updateDevice(
            @PathVariable UUID id,
            @Valid @RequestBody DeviceDetailsDTO deviceDetailsDTO) {

        if (!id.equals(deviceDetailsDTO.getId())) {
            return ResponseEntity.badRequest().build();
        }

        DeviceDetailsDTO updatedDevice = deviceService.updateDevice(id, deviceDetailsDTO);
        return ResponseEntity.ok(updatedDevice);
    }

    @Operation(summary = "Patch device", description = "Updates specific fields of a device.")
    @PatchMapping("/{id}")
    public ResponseEntity<DeviceDetailsDTO> patchDevice(
            @PathVariable UUID id,
            @RequestBody Map<String, Object> updates) {

        DeviceDetailsDTO patchedDevice = deviceService.patchDevice(id, updates);
        return ResponseEntity.ok(patchedDevice);
    }

    @Operation(summary = "Assign device to user", description = "Links a specific device to a user.")
    @PostMapping("/{deviceId}/assign/{userId}")
    public ResponseEntity<DeviceDetailsDTO> assignDeviceToUser(
            @PathVariable UUID deviceId,
            @PathVariable UUID userId) {

        DeviceDetailsDTO assignedDevice = deviceService.assignDeviceToUser(deviceId, userId);
        return ResponseEntity.ok(assignedDevice);
    }

    @Operation(summary = "Unassign device", description = "Removes the user link from a device, making it unassigned.")
    @PostMapping("/{deviceId}/unassign")
    public ResponseEntity<DeviceDetailsDTO> unassignDevice(@PathVariable UUID deviceId) {
        DeviceDetailsDTO unassignedDevice = deviceService.unassignDevice(deviceId);
        return ResponseEntity.ok(unassignedDevice);
    }
}