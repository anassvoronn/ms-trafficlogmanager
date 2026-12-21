package org.nastya.ms_trafficlogmanager.services;

import org.nastya.ms_trafficlogmanager.entity.Rule;
import org.nastya.ms_trafficlogmanager.entity.RuleTemplate;

import java.util.UUID;

public interface RuleMapper {
    Rule toEntity(UUID deviceId, RuleTemplate template);
}
