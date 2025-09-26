package com.example.areacalculator;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.Refill;
import java.time.Duration;



@RestController
public class AreaCalculationController {
    private final Bucket bucket;
    private static final Logger log = LoggerFactory.getLogger(AreaCalculationController.class);

    public AreaCalculationController() {
        Bandwidth limit = Bandwidth.classic(5, Refill.greedy(5, Duration.ofMinutes(1)));
        this.bucket = Bucket.builder()
            .addLimit(limit)
            .build();
    }

    @PostMapping(value = "/api/v1/area/rectangle")
    public ResponseEntity<AreaV1> rectangle(HttpServletRequest request, @RequestBody RectangleDimensionsV1 dimensions) {
        // Log all request headers
        request.getHeaderNames().asIterator().forEachRemaining(h -> log.debug("Header: {}={}", h, request.getHeader(h)));
        // Log body (dimensions)
        log.debug("Request body - length: {}, width: {}", dimensions.getLength(), dimensions.getWidth());

        if (bucket.tryConsume(1)) {
            return ResponseEntity.ok(new AreaV1("rectangle", dimensions.getLength() * dimensions.getWidth()));
        }
        return ResponseEntity.status(org.springframework.http.HttpStatus.TOO_MANY_REQUESTS).build();
    }
}
