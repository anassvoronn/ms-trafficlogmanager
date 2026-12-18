package org.nastya.ms_trafficlogmanager.services;

import lombok.RequiredArgsConstructor;
import org.nastya.ms_trafficlogmanager.entity.RuleTemplate;
import org.nastya.ms_trafficlogmanager.records.RuleTemplateRequest;
import org.nastya.ms_trafficlogmanager.repository.RuleTemplateRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
@Service
@RequiredArgsConstructor
public class RuleTemplateService {

    private final RuleTemplateRepository repository;
    private final RuleTemplateMapper mapper;

    public RuleTemplate create(RuleTemplateRequest request) {
        RuleTemplate template = mapper.toEntity(request);

        template.setId(UUID.randomUUID());
        template.setCreatedAt(Instant.now());

        return repository.save(template);
    }

    public RuleTemplate getById(UUID id) {
        return repository.findById(id).orElseThrow(() -> new IllegalArgumentException("Template not found: " + id));
    }

    public List<RuleTemplate> getAll() {
        return repository.findAll();
    }

    public RuleTemplate update(UUID id, RuleTemplateRequest request) {
        RuleTemplate template = getById(id);

        mapper.updateEntity(template, request);

        return repository.save(template);
    }

    public void delete(UUID id) {
        repository.deleteById(id);
    }
}