package com.example.demoapi.api;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Collections;

@RestController
@RequestMapping("/api")
public class ApiController {

    private static final Logger logger = LoggerFactory.getLogger(ApiController.class);

    @GetMapping("/ping")
    public ResponseEntity<String> ping(HttpServletRequest request) {
        printHeaders(request);
        return ResponseEntity.ok("pong");
    }

    @GetMapping("/data")
    public ResponseEntity<Map<String, Object>> data(HttpServletRequest request) {
        printHeaders(request);
        Map<String, Object> body = new HashMap<>();
        body.put("time", Instant.now().toString());
        body.put("message", "Hello from /api/data");
        return ResponseEntity.ok(body);
    }

    private void printHeaders(HttpServletRequest request) {
        logger.info("=== DEBUG: Request Headers ===");
        logger.info("Remote Address: {}", request.getRemoteAddr());
        logger.info("Request URI: {}", request.getRequestURI());
        
        Collections.list(request.getHeaderNames()).forEach(headerName -> {
            String headerValue = request.getHeader(headerName);
            logger.info("Header: {} = {}", headerName, headerValue);
        });
        
        logger.info("X-User-Id header specifically: {}", request.getHeader("X-User-Id"));
        logger.info("===============================");
    }
}
