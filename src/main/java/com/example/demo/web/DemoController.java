package com.example.demo.web;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class DemoController {

    private static final Logger log = LoggerFactory.getLogger(DemoController.class);
    private static final int MAX_NAME_LENGTH = 100;

    @GetMapping("/")
    public Map<String, Object> status() {
        log.debug("Status endpoint called");
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("status", "UP");
        response.put("message", "Spring Boot DevOps demo application is running successfully");
        response.put("timestamp", Instant.now().toString());
        return response;
    }

    /** GET /welcome?name=Alice -> "Welcome Alice" */
    @GetMapping("/welcome")
    public String welcome(@RequestParam("name") String name) {
        String trimmed = name.trim();
        if (trimmed.isEmpty() || trimmed.length() > MAX_NAME_LENGTH) {
            log.warn("Rejected welcome request: name blank or longer than {} chars", MAX_NAME_LENGTH);
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "name must be 1-" + MAX_NAME_LENGTH + " characters");
        }
        log.info("Welcoming '{}'", LogSanitizer.clean(trimmed));
        return "Welcome " + trimmed;
    }
}
