package org.nastya.ms_trafficlogmanager.components;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.nastya.ms_trafficlogmanager.entity.Rule;
import org.nastya.ms_trafficlogmanager.records.TrafficLog;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.random.RandomGenerator;

@Slf4j
@Component
@RequiredArgsConstructor
public class TrafficLogGenerator {

    private static final long MIN_FILE_SIZE = 2L * 1024 * 1024;
    private static final long MAX_FILE_SIZE = 30L * 1024 * 1024;

    private final RuleSelector ruleSelector;
    private final NetworkDataGenerator networkDataGenerator;
    private final ObjectMapper objectMapper;

    public long generate(UUID deviceId, List<Rule> rules, RandomGenerator random, Consumer<TrafficLog> consumer, BooleanSupplier shouldContinue) {
        if (rules == null || rules.isEmpty()) {
            throw new IllegalArgumentException("No assigned rules");
        }

        long targetSize = random.nextLong(MIN_FILE_SIZE, MAX_FILE_SIZE + 1);
        long generatedBytes = 0;
        long generatedLogs = 0;

        log.info("Starting generation for device={}, targetSize={} MB",
                deviceId,
                String.format("%.2f", targetSize / (1024.0 * 1024.0)));

        Instant previousTimestamp = Instant.now();

        while (generatedBytes < targetSize && shouldContinue.getAsBoolean()) {
            Instant timestamp = Instant.now();
            Rule rule = ruleSelector.select(rules, random);

            TrafficLog trafficLog = new TrafficLog(
                    previousTimestamp,
                    timestamp,
                    deviceId,
                    networkDataGenerator.generateIp(random),
                    networkDataGenerator.generatePort(random),
                    networkDataGenerator.generateIp(random),
                    rule.getPort() != null ? rule.getPort() : networkDataGenerator.generatePort(random),
                    rule.getProtocol(),
                    rule.getAction(),
                    networkDataGenerator.generateBytes(random),
                    networkDataGenerator.generateBytes(random),
                    rule.getId()
            );

            byte[] json = objectMapper.writeValueAsBytes(trafficLog);

            generatedBytes += json.length + 1L;

            consumer.accept(trafficLog);

            generatedLogs++;
            previousTimestamp = timestamp;
        }

        log.info("Generation batch finished for device={}. Logs={}, size={} MB",
                deviceId,
                generatedLogs,
                String.format("%.2f", generatedBytes / (1024.0 * 1024.0)));

        return generatedLogs;
    }
}