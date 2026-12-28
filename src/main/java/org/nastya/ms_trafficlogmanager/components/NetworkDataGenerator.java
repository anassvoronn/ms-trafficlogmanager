package org.nastya.ms_trafficlogmanager.components;

import org.springframework.stereotype.Component;
import java.util.random.RandomGenerator;

@Component
public class NetworkDataGenerator {

    public String generateIp(RandomGenerator random) {
        return "%d.%d.%d.%d".formatted(
                random.nextInt(1, 224),
                random.nextInt(256),
                random.nextInt(256),
                random.nextInt(256)
        );
    }

    public int generatePort(RandomGenerator random) {
        return random.nextInt(1024, 65536);
    }

    public long generateBytes(RandomGenerator random) {
        return random.nextLong(1, 1_000_001);
    }
}