package org.nastya.ms_trafficlogmanager.controller;

import lombok.RequiredArgsConstructor;
import org.nastya.ms_trafficlogmanager.entity.GenerationJob;
import org.nastya.ms_trafficlogmanager.records.GenerationRequest;
import org.nastya.ms_trafficlogmanager.services.TrafficLogGenerationService;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/traffic-generation")
public class GenerationController {

    private final TrafficLogGenerationService generationService;

    @PostMapping("/start")
    public List<GenerationJob> start(@RequestBody GenerationRequest request) {
        return generationService.startAll(request);
    }

    @PostMapping("/stop/{tenantId}")
    public List<GenerationJob> stop(@PathVariable UUID tenantId) {
        return generationService.stop(tenantId);
    }
}