package org.nastya.ms_trafficlogmanager.services;

import org.nastya.ms_trafficlogmanager.entity.DeviceRule;
import org.nastya.ms_trafficlogmanager.entity.RuleTemplate;

import java.util.UUID;

public interface DeviceRuleMapper {
    DeviceRule toEntity(UUID deviceId, RuleTemplate template);
}
