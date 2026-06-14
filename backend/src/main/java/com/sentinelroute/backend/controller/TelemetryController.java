package com.sentinelroute.backend.controller;

import com.sentinelroute.backend.dto.LocationUpdateDTO;
import com.sentinelroute.backend.infra.RabbitMQConfig;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/telemetry")
public class TelemetryController {

    private final RabbitTemplate rabbitTemplate;

    // Spring automatically injects the pre-configured RabbitTemplate
    public TelemetryController(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    @PostMapping("/location")
    public ResponseEntity<String> ingestLocation(@RequestBody LocationUpdateDTO locationUpdate) {

        // Non-blocking handoff: Publish directly into the AMQP Exchange
        rabbitTemplate.convertAndSend(
            RabbitMQConfig.EXCHANGE_NAME,
            RabbitMQConfig.TELEMETRY_ROUTING_KEY,
            locationUpdate
        );

        // Instantly return an HTTP 202 Accepted to the client device (~1-2ms execution time)
        return ResponseEntity.accepted().body("Telemetry packet queued successfully.");
    }

}