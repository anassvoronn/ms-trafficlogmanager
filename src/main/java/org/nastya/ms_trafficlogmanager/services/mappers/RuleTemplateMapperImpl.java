package org.nastya.ms_trafficlogmanager.services.mappers;

import org.nastya.ms_trafficlogmanager.entity.RuleTemplate;
import org.nastya.ms_trafficlogmanager.records.RuleTemplateRequest;
import org.nastya.ms_trafficlogmanager.services.RuleTemplateMapper;
import org.springframework.stereotype.Component;

@Component
public class RuleTemplateMapperImpl implements RuleTemplateMapper {

    public RuleTemplate toEntity(RuleTemplateRequest request) {
        RuleTemplate template = new RuleTemplate();

        template.setName(request.name());
        template.setProtocol(request.protocol());
        template.setPort(request.port());
        template.setAction(request.action());
        template.setSource(request.source());
        template.setDestination(request.destination());

        return template;
    }

    public void updateEntity(RuleTemplate template, RuleTemplateRequest request) {
        template.setName(request.name());
        template.setProtocol(request.protocol());
        template.setPort(request.port());
        template.setAction(request.action());
        template.setSource(request.source());
        template.setDestination(request.destination());
    }
}
