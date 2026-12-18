package org.nastya.ms_trafficlogmanager.services.mappers;

import org.nastya.ms_trafficlogmanager.entity.DeviceRule;
import org.nastya.ms_trafficlogmanager.entity.RuleTemplate;
import org.nastya.ms_trafficlogmanager.services.DeviceRuleMapper;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.UUID;

@Component
public class DeviceRuleMapperImpl implements DeviceRuleMapper {

    public DeviceRule toEntity(UUID deviceId, RuleTemplate template) {
        return new DeviceRule(
                UUID.randomUUID(),
                deviceId,
                template.getId(),
                template.getName(),
                template.getProtocol(),
                template.getPort(),
                template.getAction(),
                Instant.now()
        );
    }
}