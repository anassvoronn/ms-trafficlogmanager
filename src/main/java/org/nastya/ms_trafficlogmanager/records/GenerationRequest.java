package org.nastya.ms_trafficlogmanager.records;

import java.util.UUID;

public record GenerationRequest(
        UUID tenantId,
        long intervalMilliseconds,
        long durationSeconds
) {
}