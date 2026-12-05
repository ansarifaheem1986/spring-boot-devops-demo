package com.example.demo;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.availability.AvailabilityChangeEvent;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.ContextClosedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.env.Environment;

@SpringBootApplication
public class DemoApplication {

    private static final Logger log = LoggerFactory.getLogger(DemoApplication.class);

    private final Environment environment;

    public DemoApplication(Environment environment) {
        this.environment = environment;
    }

    public static void main(String[] args) {
        SpringApplication.run(DemoApplication.class, args);
        log.info("Demo Server Started");
    }

    @EventListener(ApplicationReadyEvent.class)
    public void onReady() {
        log.info("{} started on port {} (java {}, profiles {})",
                environment.getProperty("spring.application.name"),
                environment.getProperty("local.server.port"),
                System.getProperty("java.version"),
                String.join(",", environment.getActiveProfiles()));
    }

    @EventListener
    public void onAvailabilityChange(AvailabilityChangeEvent<?> event) {
        log.info("Availability state changed: {}", event.getState());
    }

    @EventListener(ContextClosedEvent.class)
    public void onShutdown() {
        log.info("Shutdown requested, draining in-flight requests");
    }
}
