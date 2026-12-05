package com.example.demo.web;

import java.io.IOException;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Logs one line per request (method, path, status, duration) and tags every log line
 * produced while handling it with a request id. Honours an incoming X-Request-Id header
 * (e.g. from an ingress) and echoes it back on the response.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class RequestLoggingFilter extends OncePerRequestFilter {

    static final String REQUEST_ID_HEADER = "X-Request-Id";
    private static final String MDC_KEY = "requestId";
    private static final Logger log = LoggerFactory.getLogger(RequestLoggingFilter.class);

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String requestId = request.getHeader(REQUEST_ID_HEADER);
        if (requestId == null || requestId.isBlank() || requestId.length() > 64) {
            requestId = UUID.randomUUID().toString();
        }
        requestId = LogSanitizer.clean(requestId);

        long start = System.nanoTime();
        MDC.put(MDC_KEY, requestId);
        response.setHeader(REQUEST_ID_HEADER, requestId);
        try {
            chain.doFilter(request, response);
        } catch (Exception ex) {
            log.error("Unhandled exception for {} {}", request.getMethod(), LogSanitizer.clean(request.getRequestURI()), ex);
            throw ex;
        } finally {
            long millis = (System.nanoTime() - start) / 1_000_000;
            int status = response.getStatus();
            String path = LogSanitizer.clean(request.getRequestURI());
            // Probe traffic hits every few seconds per pod; keep it out of INFO logs.
            if (path.startsWith("/actuator/health")) {
                log.debug("{} {} -> {} ({} ms)", request.getMethod(), path, status, millis);
            } else if (status >= 500) {
                log.error("{} {} -> {} ({} ms)", request.getMethod(), path, status, millis);
            } else if (status >= 400) {
                log.warn("{} {} -> {} ({} ms)", request.getMethod(), path, status, millis);
            } else {
                log.info("{} {} -> {} ({} ms)", request.getMethod(), path, status, millis);
            }
            MDC.remove(MDC_KEY);
        }
    }
}
