package org.nastya.ms_trafficlogmanager.entity;

import lombok.Data;
import org.nastya.ms_trafficlogmanager.enums.JobStatus;

import java.time.Instant;
import java.util.UUID;

@Data
public class GenerationJob {

    private UUID id;
    private UUID deviceId;

    private JobStatus status;

    private long generatedLogs;

    private Instant startedAt;
    private Instant completedAt;

    private String filePath;
}