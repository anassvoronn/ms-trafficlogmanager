package org.nastya.ms_trafficlogmanager.services.mappers;

import org.nastya.ms_trafficlogmanager.entity.Rule;
import org.nastya.ms_trafficlogmanager.entity.RuleTemplate;
import org.nastya.ms_trafficlogmanager.services.RuleMapper;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.UUID;

@Component
public class RuleMapperImpl implements RuleMapper {

    public Rule toEntity(UUID deviceId, RuleTemplate template) {
        return new Rule(
                UUID.randomUUID(),
                deviceId,
                template.getId(),
                template.getName(),
                template.getProtocol(),
                template.getPort(),
                template.getAction(),
                Instant.now(),
                template.getSource(),
                template.getDestination()
        );
    }
}