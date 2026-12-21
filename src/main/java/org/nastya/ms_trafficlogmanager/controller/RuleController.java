package org.nastya.ms_trafficlogmanager.controller;

import lombok.RequiredArgsConstructor;
import org.nastya.ms_trafficlogmanager.entity.Rule;
import org.nastya.ms_trafficlogmanager.records.AssignRuleRequest;
import org.nastya.ms_trafficlogmanager.services.RuleService;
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
public class RuleController {

    private final RuleService deviceRuleService;

    @PostMapping
    public Rule assignRule(@PathVariable UUID deviceId, @RequestBody AssignRuleRequest request) {
        return deviceRuleService.assignTemplate(deviceId, request.templateId());
    }

    @DeleteMapping("/{ruleId}")
    public int delete(@PathVariable UUID deviceId, @PathVariable UUID ruleId) {
        return deviceRuleService.delete(deviceId, ruleId);
    }
}