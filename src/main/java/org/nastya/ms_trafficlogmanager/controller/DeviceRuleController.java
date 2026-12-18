package org.nastya.ms_trafficlogmanager.controller;

import lombok.RequiredArgsConstructor;
import org.nastya.ms_trafficlogmanager.entity.DeviceRule;
import org.nastya.ms_trafficlogmanager.records.AssignRuleRequest;
import org.nastya.ms_trafficlogmanager.services.DeviceRuleService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/devices/{deviceId}/rules")
@RequiredArgsConstructor
public class DeviceRuleController {

    private final DeviceRuleService deviceRuleService;

    @PostMapping
    public DeviceRule assignRule(@PathVariable UUID deviceId, @RequestBody AssignRuleRequest request) {
        return deviceRuleService.assignTemplate(deviceId, request.templateId());
    }

    @DeleteMapping("/{ruleId}")
    public int delete(@PathVariable UUID deviceId, @PathVariable UUID ruleId) {
        return deviceRuleService.delete(deviceId, ruleId);
    }
}