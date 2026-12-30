package org.nastya.ms_trafficlogmanager.components;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.nastya.ms_trafficlogmanager.records.TrafficLog;
import org.springframework.stereotype.Component;
import tools.jackson.core.JsonGenerator;
import tools.jackson.databind.ObjectMapper;

import java.io.BufferedOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

@Slf4j
@Component
@RequiredArgsConstructor
public class TrafficLogWriter {

    private static final int BATCH_SIZE = 500;

    private final ObjectMapper objectMapper;

    public LogFile open(Path path) throws IOException {
        OutputStream outputStream = new BufferedOutputStream(
                Files.newOutputStream(path, StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE), 64 * 1024
        );

        JsonGenerator jsonGenerator = objectMapper.createGenerator(outputStream);

        log.info("Opened traffic log file: {}", path);

        return new LogFile(jsonGenerator);
    }

    public static class LogFile implements AutoCloseable {

        private final JsonGenerator jsonGenerator;
        private int pendingRecords;

        private LogFile(JsonGenerator jsonGenerator) {
            this.jsonGenerator = jsonGenerator;
        }

        public void write(TrafficLog trafficLog) {
            jsonGenerator.writePOJO(trafficLog);
            jsonGenerator.writeRaw('\n');

            pendingRecords++;

            if (pendingRecords >= BATCH_SIZE) {
                flushBatch();
            }
        }

        private void flushBatch() {
            jsonGenerator.flush();
            pendingRecords = 0;
        }

        @Override
        public void close() {
            jsonGenerator.close();
        }
    }
}