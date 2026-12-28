package org.nastya.ms_trafficlogmanager.components;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.nastya.ms_trafficlogmanager.records.TrafficLog;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

@Slf4j
@Component
@RequiredArgsConstructor
public class TrafficLogWriter {

    private final ObjectMapper objectMapper;

    public void write(Path path, TrafficLog trafficLog) throws IOException {
        Files.createDirectories(path.getParent());

        byte[] json = objectMapper.writeValueAsBytes(trafficLog);

        try (OutputStream outputStream = Files.newOutputStream(path, StandardOpenOption.CREATE, StandardOpenOption.APPEND)) {
            outputStream.write(json);
            outputStream.write('\n');
        }
    }
}