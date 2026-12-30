package org.nastya.ms_trafficlogmanager.records;

public record GenerationRequest(
        long intervalMilliseconds,
        long durationSeconds
) {
}