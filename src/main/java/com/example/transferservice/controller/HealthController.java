
package com.example.transferservice.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class HealthController {

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "OK", "service", "Transfer Service");
    }

    @GetMapping("/info")
    public Map<String, Object> info() {
        return Map.of(
                "name", "Transfer Service",
                "version", "1.0.0",
                "status", "running"
        );
    }
}


