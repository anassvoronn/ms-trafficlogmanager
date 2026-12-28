package org.nastya.ms_trafficlogmanager.services;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.nastya.ms_trafficlogmanager.components.TrafficLogGenerator;
import org.nastya.ms_trafficlogmanager.components.TrafficLogWriter;
import org.nastya.ms_trafficlogmanager.entity.Device;
import org.nastya.ms_trafficlogmanager.entity.GenerationJob;
import org.nastya.ms_trafficlogmanager.entity.Rule;
import org.nastya.ms_trafficlogmanager.enums.JobStatus;
import org.nastya.ms_trafficlogmanager.records.GenerationRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;

@Slf4j
@Service
@RequiredArgsConstructor
public class TrafficLogGenerationService {

    private final DeviceService deviceService;
    private final RuleService deviceRuleService;
    private final TrafficLogGenerator generator;
    private final TrafficLogWriter writer;

    private final ScheduledExecutorService generationScheduler;
    private final ExecutorService virtualThreadExecutor;

    @Value("${traffic-logs.directory}")
    private String outputDirectory;

    private final Map<UUID, GenerationRun> activeJobs = new ConcurrentHashMap<>();

    public List<GenerationJob> startAll(GenerationRequest request) {
        validateRequest(request);

        log.info("Starting generation for tenant={}, interval={} milliseconds", request.tenantId(), request.intervalMilliseconds());

        List<Device> devices = deviceService.getAllByTenantId(request.tenantId());

        if (devices.isEmpty()) {
            throw new IllegalArgumentException("No devices found for tenant: " + request.tenantId());
        }

        List<GenerationJob> jobs = new ArrayList<>();

        for (Device device : devices) {
            List<Rule> rules = deviceRuleService.getByDeviceId(device.getId());

            if (rules.isEmpty()) {
                log.warn("Skipping device {} because it has no assigned rules", device.getId());
                continue;
            }

            jobs.add(start(device, rules, request.intervalMilliseconds(), request.durationSeconds()));
        }

        log.info("Generation started for tenant={}. Jobs={}", request.tenantId(), jobs.size());

        return jobs;
    }

    public List<GenerationJob> stop(UUID tenantId) {
        List<GenerationJob> stoppedJobs = new ArrayList<>();

        for (GenerationRun run : activeJobs.values()) {
            if (run.getTenantId().equals(tenantId)) {
                run.finish(JobStatus.STOPPED);
                stoppedJobs.add(run.getJob());
            }
        }

        if (stoppedJobs.isEmpty()) {
            throw new IllegalArgumentException("No active generation jobs found for tenant: " + tenantId);
        }

        return stoppedJobs;
    }

    private GenerationJob start(Device device, List<Rule> rules, long intervalMilliseconds, long durationSeconds) {
        GenerationJob job = new GenerationJob();
        job.setId(UUID.randomUUID());
        job.setDeviceId(device.getId());
        job.setStatus(JobStatus.IN_PROGRESS);
        job.setStartedAt(Instant.now());

        GenerationRun run = new GenerationRun(
                job,
                device,
                rules,
                intervalMilliseconds,
                durationSeconds,
                generator,
                writer,
                generationScheduler,
                virtualThreadExecutor,
                outputDirectory,
                activeJobs::remove
        );

        activeJobs.put(job.getId(), run);
        run.start();

        return job;
    }

    private void validateRequest(GenerationRequest request) {
        if (request == null || request.intervalMilliseconds() <= 0) {
            throw new IllegalArgumentException("Interval must be positive");
        }

        if (request.tenantId() == null) {
            throw new IllegalArgumentException("tenantId must not be null");
        }

        if (request.durationSeconds() <= 0) {
            throw new IllegalArgumentException("Duration must be positive");
        }
    }
}