package org.nastya.ms_trafficlogmanager.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;

@Configuration
public class GenerationExecutorConfig {

    @Bean
    public ScheduledExecutorService generationScheduler() {
        return Executors.newScheduledThreadPool(2);
    }

    @Bean
    public ExecutorService virtualThreadExecutor() {
        return Executors.newVirtualThreadPerTaskExecutor();
    }
}