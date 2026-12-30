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

        log.info("Starting generation for all tenants. Interval={} ms, duration={} sec", request.intervalMilliseconds(), request.durationSeconds());

        List<Device> devices = deviceService.getAll();

        if (devices.isEmpty()) {
            throw new IllegalArgumentException("No devices found");
        }

        log.info("Found {} devices across all tenants", devices.size());

        List<GenerationJob> jobs = new ArrayList<>();

        for (Device device : devices) {
            log.info("Processing device={}, tenant={}", device.getId(), device.getTenantId());

            List<Rule> rules = deviceRuleService.getByDeviceId(device.getId());

            if (rules.isEmpty()) {
                log.warn("Skipping device {} because it has no assigned rules", device.getId());
                continue;
            }

            GenerationJob job = start(device, rules, request.intervalMilliseconds(), request.durationSeconds());

            jobs.add(job);
        }

        log.info("Generation started for all tenants. Jobs={}", jobs.size());

        return jobs;
    }

    public List<GenerationJob> stop() {
        List<GenerationJob> stoppedJobs = new ArrayList<>();

        for (GenerationRun run : activeJobs.values()) {
            run.finish(JobStatus.STOPPED);
            stoppedJobs.add(run.getJob());
        }

        if (stoppedJobs.isEmpty()) {
            throw new IllegalArgumentException("No active generation jobs found");
        }

        log.info("Stop requested for {} generation jobs", stoppedJobs.size());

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

        if (request.durationSeconds() <= 0) {
            throw new IllegalArgumentException("Duration must be positive");
        }
    }
}