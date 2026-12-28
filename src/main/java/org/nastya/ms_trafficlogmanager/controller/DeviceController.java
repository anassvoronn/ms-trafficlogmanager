package org.nastya.ms_trafficlogmanager.controller;

import lombok.RequiredArgsConstructor;
import org.nastya.ms_trafficlogmanager.entity.Device;
import org.nastya.ms_trafficlogmanager.records.BulkCreateDevicesRequest;
import org.nastya.ms_trafficlogmanager.records.DeviceRequest;
import org.nastya.ms_trafficlogmanager.services.DeviceService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/devices")
@RequiredArgsConstructor
public class DeviceController {

    private final DeviceService deviceService;

    @PostMapping
    public Device create(@RequestBody DeviceRequest request) {
        return deviceService.create(
                request.name(), request.type(),
                request.tenantId(), request.firewallBrand());
    }

    @GetMapping("/{id}")
    public Device getById(@PathVariable UUID id) {
        return deviceService.getById(id);
    }

    @GetMapping
    public List<Device> getAll() {
        return deviceService.getAll();
    }

    @PostMapping("/bulk")
    public List<Device> createBulk(@RequestBody BulkCreateDevicesRequest request) {
        return deviceService.createBulk(
                request.numberOfDevices(),
                request.rulesPerDevice(),
                request.randomSeed()
        );
    }
}