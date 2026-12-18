package org.nastya.ms_trafficlogmanager.services;

import lombok.RequiredArgsConstructor;
import org.nastya.ms_trafficlogmanager.entity.DeviceRule;
import org.nastya.ms_trafficlogmanager.entity.RuleTemplate;
import org.nastya.ms_trafficlogmanager.repository.DeviceRuleRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DeviceRuleService {

    private final DeviceRuleRepository repository;
    private final RuleTemplateService templateService;
    private final DeviceRuleMapper mapper;

    public DeviceRule assignTemplate(UUID deviceId, UUID templateId) {
        RuleTemplate template = templateService.getById(templateId);

        if (repository.existsByDeviceIdAndTemplateId(deviceId, templateId)) {
            throw new IllegalArgumentException("Template is already assigned to this device");
        }

        DeviceRule rule = mapper.toEntity(deviceId, template);

        return repository.save(rule);
    }

    public void assignTemplates(UUID deviceId, List<RuleTemplate> templates) {
        List<DeviceRule> rules = templates.stream()
                .map(template -> mapper.toEntity(deviceId, template))
                .toList();

        repository.saveAll(rules);
    }

    public List<DeviceRule> getByDeviceId(UUID deviceId) {
        return repository.findAllByDeviceId(deviceId);
    }

    public int delete(UUID deviceId, UUID ruleId) {
        return repository.deleteByIdAndDeviceId(ruleId, deviceId);
    }
}