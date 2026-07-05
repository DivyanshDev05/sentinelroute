package com.sentinelroute.backend.service;

import java.util.UUID;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Service
public class GeospatialService {
    
    private final StringRedisTemplate redisTemplate;

    //Key space convention for tracking live telemetry positions
    private static final String POSITION_KEY_PREFIX = "sentinel:live_positions:";
    //Key space convention for caching route polylines to avoid Postgres I/O loops
    private static final String POLYLINE_KEY_PREFIX = "sentinel:polylines:";

    public GeospatialService(StringRedisTemplate redisTemplate){
        this.redisTemplate = redisTemplate;
    }

    /**
     * Caches a vehicle's active coordinate into Redis using a standard key mapping
     */
    public void updateLivePosition(UUID tripId, double latitude, double longitude){
        String key = POSITION_KEY_PREFIX + tripId.toString();
        // Store coordinates as a comma-separated string string value for rapid retrieval
        String val = latitude + "," + longitude;
        redisTemplate.opsForValue().set(key, val);
    }

    /**
     * Caches the target trip polyline for fast access by the background worker threads
     */
    public void cacheRoutePolyline(UUID tripId, String polyline){
        String key = POLYLINE_KEY_PREFIX + tripId.toString();
        redisTemplate.opsForValue().set(key, polyline);
    }

    /**
     * Retrieves the cached polyline instantly from memory
     */
    public String getCachedPolyline(UUID tripId) {
        return redisTemplate.opsForValue().get(POLYLINE_KEY_PREFIX + tripId.toString());
    }
}
