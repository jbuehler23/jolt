package com.example.controller;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class HelloController {

    @GetMapping("/hello")
    public HelloResponse hello(@RequestParam(defaultValue = "World") String name) {
        return new HelloResponse("Hello, " + name + "!");
    }

    @GetMapping("/health")
    public HealthResponse health() {
        return new HealthResponse("UP", System.currentTimeMillis());
    }

    record HelloResponse(String message) {}
    record HealthResponse(String status, long timestamp) {}
}
