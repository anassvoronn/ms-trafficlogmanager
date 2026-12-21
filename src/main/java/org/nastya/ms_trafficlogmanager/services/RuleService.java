package org.nastya.ms_trafficlogmanager.services;

import lombok.RequiredArgsConstructor;
import org.nastya.ms_trafficlogmanager.entity.Rule;
import org.nastya.ms_trafficlogmanager.entity.RuleTemplate;
import org.nastya.ms_trafficlogmanager.repository.RuleRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RuleService {

    private final RuleRepository repository;
    private final RuleTemplateService templateService;
    private final RuleMapper mapper;

    public Rule assignTemplate(UUID deviceId, UUID templateId) {
        RuleTemplate template = templateService.getById(templateId);

        if (repository.existsByDeviceIdAndTemplateId(deviceId, templateId)) {
            throw new IllegalArgumentException("Template is already assigned to this device");
        }

        Rule rule = mapper.toEntity(deviceId, template);

        return repository.save(rule);
    }

    public void assignTemplates(UUID deviceId, List<RuleTemplate> templates) {
        List<Rule> rules = templates.stream()
                .map(template -> mapper.toEntity(deviceId, template))
                .toList();

        repository.saveAll(rules);
    }

    public List<Rule> getByDeviceId(UUID deviceId) {
        return repository.findAllByDeviceId(deviceId);
    }

    public int delete(UUID deviceId, UUID ruleId) {
        return repository.deleteByIdAndDeviceId(ruleId, deviceId);
    }
}