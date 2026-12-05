package com.example.demo;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class DemoApplicationTests {

    @Autowired
    private TestRestTemplate rest;

    @Test
    void welcomeReturnsGreeting() {
        ResponseEntity<String> res = rest.getForEntity("/welcome?name=Alice", String.class);
        assertThat(res.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(res.getBody()).isEqualTo("Welcome Alice");
        assertThat(res.getHeaders().getFirst("X-Request-Id")).isNotBlank();
    }

    @Test
    void welcomeWithoutNameIsBadRequest() {
        assertThat(rest.getForEntity("/welcome", String.class).getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(rest.getForEntity("/welcome?name={n}", String.class, "   ").getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void livenessAndReadinessProbesAreUp() {
        for (String path : new String[] {"/actuator/health/liveness", "/actuator/health/readiness"}) {
            ResponseEntity<String> res = rest.getForEntity(path, String.class);
            assertThat(res.getStatusCode()).as(path).isEqualTo(HttpStatus.OK);
            assertThat(res.getBody()).as(path).contains("\"UP\"");
        }
    }
}
