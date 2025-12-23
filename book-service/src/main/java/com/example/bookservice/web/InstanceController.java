package com.example.bookservice.web;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

/**
 * Controller for exposing instance information.
 * Useful for debugging and monitoring in distributed environments.
 */
@RestController
public class InstanceController {

    @Value("${server.port}")
    private int serverPort;

    @GetMapping("/api/debug/instance")
    public String instance() {
        String hostname = System.getenv().getOrDefault("HOSTNAME", "local");
        return "instance=" + hostname + " internalPort=" + serverPort;
    }
}
