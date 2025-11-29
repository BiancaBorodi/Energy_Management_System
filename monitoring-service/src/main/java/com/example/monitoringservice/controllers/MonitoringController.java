package com.example.monitoringservice.controllers;

import com.example.monitoringservice.entities.HourlyConsumption;
import com.example.monitoringservice.services.MonitoringService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/monitoring")
public class MonitoringController {

    private final MonitoringService monitoringService;

    public MonitoringController(MonitoringService monitoringService) {
        this.monitoringService = monitoringService;
    }

    @GetMapping("/{deviceId}")
    public ResponseEntity<List<HourlyConsumption>> getConsumption(@PathVariable UUID deviceId) {
        return ResponseEntity.ok(monitoringService.getConsumptionForDevice(deviceId));
    }
}