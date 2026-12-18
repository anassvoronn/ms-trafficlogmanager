package org.nastya.ms_trafficlogmanager.controller;

import lombok.RequiredArgsConstructor;
import org.nastya.ms_trafficlogmanager.entity.RuleTemplate;
import org.nastya.ms_trafficlogmanager.records.RuleTemplateRequest;
import org.nastya.ms_trafficlogmanager.services.RuleTemplateService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/rule-templates")
@RequiredArgsConstructor
public class RuleTemplateController {

    private final RuleTemplateService ruleTemplateService;

    @PostMapping
    public RuleTemplate create(@RequestBody RuleTemplateRequest request) {
        return ruleTemplateService.create(request);
    }

    @GetMapping("/{id}")
    public RuleTemplate getById(@PathVariable UUID id) {
        return ruleTemplateService.getById(id);
    }

    @GetMapping
    public List<RuleTemplate> getAll() {
        return ruleTemplateService.getAll();
    }

    @PutMapping("/{id}")
    public RuleTemplate update(@PathVariable UUID id, @RequestBody RuleTemplateRequest request) {
        return ruleTemplateService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable UUID id) {
        ruleTemplateService.delete(id);
    }
}