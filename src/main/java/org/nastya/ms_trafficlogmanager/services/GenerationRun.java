package org.nastya.ms_trafficlogmanager.services;

import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.nastya.ms_trafficlogmanager.components.TrafficLogGenerator;
import org.nastya.ms_trafficlogmanager.components.TrafficLogWriter;
import org.nastya.ms_trafficlogmanager.entity.Device;
import org.nastya.ms_trafficlogmanager.entity.GenerationJob;
import org.nastya.ms_trafficlogmanager.entity.Rule;
import org.nastya.ms_trafficlogmanager.enums.JobStatus;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Consumer;

@Slf4j
public class GenerationRun {

    private static final DateTimeFormatter FILE_DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss");

    @Getter
    private final GenerationJob job;
    private final Device device;
    private final List<Rule> rules;
    private final long intervalMilliseconds;
    private final long durationSeconds;


    private final TrafficLogGenerator generator;
    private final TrafficLogWriter writer;

    private final ScheduledExecutorService generationScheduler;
    private final ExecutorService virtualThreadExecutor;

    private final String outputDirectory;
    private final Consumer<UUID> onComplete;

    private final AtomicLong generated = new AtomicLong();

    private int inFlight;
    private final AtomicBoolean stopping = new AtomicBoolean(false);
    private boolean completed;
    private JobStatus finalStatus;

    private ScheduledFuture<?> generationTask;
    private ScheduledFuture<?> durationTask;

    public GenerationRun(GenerationJob job, Device device, List<Rule> rules, long intervalMilliseconds, long durationSeconds, TrafficLogGenerator generator, TrafficLogWriter writer, ScheduledExecutorService generationScheduler, ExecutorService virtualThreadExecutor, String outputDirectory, Consumer<UUID> onComplete) {
        this.job = job;
        this.device = device;
        this.rules = List.copyOf(rules);
        this.intervalMilliseconds = intervalMilliseconds;
        this.durationSeconds = durationSeconds;
        this.generator = generator;
        this.writer = writer;
        this.generationScheduler = generationScheduler;
        this.virtualThreadExecutor = virtualThreadExecutor;
        this.outputDirectory = outputDirectory;
        this.onComplete = onComplete;
    }

    public void start() {
        log.info("[{}] Starting generation. Duration={} seconds",
                job.getId(), durationSeconds);

        generationTask = generationScheduler.scheduleAtFixedRate(
                this::generateLog,
                0,
                intervalMilliseconds,
                TimeUnit.MILLISECONDS
        );

        durationTask = generationScheduler.schedule(() -> {
                    log.info("[{}] Generation duration expired", job.getId());
                    finish(JobStatus.COMPLETED);
                },
                durationSeconds,
                TimeUnit.SECONDS
        );
    }

    private synchronized void generateLog() {
        if (stopping.get()) {
            return;
        }

        inFlight++;

        try {
            virtualThreadExecutor.submit(() -> {
                try {
                    Path path = createLogPath();
                    Files.createDirectories(createDeviceDirectory());
                    long count;

                    try (TrafficLogWriter.LogFile logFile = writer.open(path)) {
                        count = generator.generate(
                                device.getId(),
                                rules,
                                ThreadLocalRandom.current(),
                                logFile::write,
                                () -> !stopping.get()
                        );
                    }

                    long total = generated.addAndGet(count);
                    job.setGeneratedLogs(total);

                    log.info(
                            "[{}] Generation batch completed. File={}, Generated={}, total={}",
                            job.getId(), path, count, total
                    );

                } catch (Exception e) {
                    log.error("[{}] Failed to generate or write traffic logs", job.getId(), e);
                    finish(JobStatus.FAILED);

                } finally {
                    taskFinished();
                }
            });

        } catch (RejectedExecutionException e) {
            inFlight--;

            log.error("[{}] Virtual thread executor rejected task", job.getId(), e);
            finish(JobStatus.FAILED);
        }
    }

    private Path createLogPath() {
        String timestamp = FILE_DATE_FORMAT
                .withZone(ZoneId.systemDefault())
                .format(Instant.now());

        String fileName = "traffic-logs_"
                + timestamp
                + "_"
                + UUID.randomUUID().toString().substring(0, 8)
                + ".json";

        return createDeviceDirectory().resolve(fileName);
    }

    private Path createDeviceDirectory() {
        return Path.of(
                outputDirectory,
                device.getTenantId().toString(),
                device.getFirewallBrand().name(),
                device.getId().toString()
        );
    }

    public synchronized void finish(JobStatus status) {
        if (!stopping.compareAndSet(false, true)) {
            return;
        }

        log.info("[{}] Stopping generation. Status={}, inFlight={}", job.getId(), status, inFlight);

        finalStatus = status;

        if (generationTask != null) {
            generationTask.cancel(false);
        }

        if (durationTask != null) {
            durationTask.cancel(false);
        }

        if (inFlight == 0) {
            complete();
        }
    }

    private synchronized void taskFinished() {
        inFlight--;

        if (stopping.get() && inFlight == 0) {
            complete();
        }
    }

    private synchronized void complete() {
        if (completed) {
            return;
        }

        completed = true;

        job.setStatus(finalStatus);
        job.setCompletedAt(Instant.now());

        onComplete.accept(job.getId());

        log.info("[{}] Generation completed. Status={}, totalGenerated={}", job.getId(), job.getStatus(), generated.get());
    }
}