package org.nastya.ms_trafficlogmanager.services;

import org.nastya.ms_trafficlogmanager.entity.RuleTemplate;
import org.nastya.ms_trafficlogmanager.records.RuleTemplateRequest;

public interface RuleTemplateMapper {

    RuleTemplate toEntity(RuleTemplateRequest request);

    void updateEntity(RuleTemplate template, RuleTemplateRequest request);
}