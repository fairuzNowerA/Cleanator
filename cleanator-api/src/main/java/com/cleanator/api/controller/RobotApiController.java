package com.cleanator.api.controller;

import com.cleanator.api.service.RobotApiService;
import com.cleanator.core.model.CleaningTask;
import com.cleanator.core.model.RobotState;
import com.cleanator.core.model.SensorData;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * REST API — mobile companion endpoints.
 */
@RestController
@RequestMapping("/api/robot")
public class RobotApiController {

    private final RobotApiService service;

    public RobotApiController(RobotApiService service) {
        this.service = service;
    }

    @GetMapping("/status")
    public ResponseEntity<Map<String, String>> getStatus() {
        RobotState state = service.getState();
        return ResponseEntity.ok(Map.of("state", state.name()));
    }

    @PostMapping("/start")
    public ResponseEntity<Map<String, String>> startCleaning(
            @RequestParam(defaultValue = "ZONE_A") String zone,
            @RequestParam(defaultValue = "STANDARD") String mode) {
        CleaningTask task = new CleaningTask(zone, CleaningTask.CleaningMode.valueOf(mode));
        String result = service.startCleaning(task);
        return ResponseEntity.ok(Map.of("result", result));
    }

    @PostMapping("/stop")
    public ResponseEntity<Map<String, String>> stopCleaning() {
        service.stopCleaning();
        return ResponseEntity.ok(Map.of("result", "STOPPED"));
    }

    @PostMapping("/dock")
    public ResponseEntity<Map<String, String>> dock() {
        service.returnToDock();
        return ResponseEntity.ok(Map.of("result", "DOCKING"));
    }

    @GetMapping("/sensors")
    public ResponseEntity<SensorData> getSensors() {
        return ResponseEntity.ok(service.getSensorData());
    }

    @GetMapping("/ping")
    public ResponseEntity<Map<String, Long>> ping() {
        return ResponseEntity.ok(Map.of("uptime_ms", service.ping()));
    }
}