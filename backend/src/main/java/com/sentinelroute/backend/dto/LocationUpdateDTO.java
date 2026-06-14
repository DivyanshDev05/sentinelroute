package com.sentinelroute.backend.dto;

import java.io.Serializable;
import java.util.UUID;

// Implementing Serializable allows Spring's AMQP Template to convert this object cleanly to a binary message
public record LocationUpdateDTO (
    UUID tripId,
    double latitude,
    double longitude,
    long timestamp
) implements Serializable {}
