package com.sentinelroute.backend.worker;

import com.sentinelroute.backend.dto.LocationUpdateDTO;
import com.sentinelroute.backend.infra.RabbitMQConfig;
import com.sentinelroute.backend.model.Trip;
import com.sentinelroute.backend.model.TripLog;
import com.sentinelroute.backend.repository.TripLogRepository;
import com.sentinelroute.backend.repository.TripRepository;
import com.sentinelroute.backend.service.GeospatialService;
import com.sentinelroute.backend.util.GeoMathUtils;
import com.sentinelroute.backend.util.GeoMathUtils.Coordinate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class RouteCheckingWorker {

    private static final Logger log = LoggerFactory.getLogger(RouteCheckingWorker.class);

    // Maximum allowed route deviation tolerance (0.05 km = 50 meters)
    private static final double ALLOWED_DEVIATION_RADIUS_KM = 0.05;

    private final GeospatialService geospatialService;
    private final TripRepository tripRepository;
    private final TripLogRepository tripLogRepository;
    private final RabbitTemplate rabbitTemplate;

    public RouteCheckingWorker(GeospatialService geospatialService,
                               TripRepository tripRepository,
                               TripLogRepository tripLogRepository,
                               RabbitTemplate rabbitTemplate) {
        this.geospatialService = geospatialService;
        this.tripRepository = tripRepository;
        this.tripLogRepository = tripLogRepository;
        this.rabbitTemplate = rabbitTemplate;
    }

    @RabbitListener(queues = RabbitMQConfig.TELEMETRY_QUEUE)
    public void processLocationUpdate(LocationUpdateDTO update) {
        log.info("Processing Telemetry Packet -> TripID: {}, Lat: {}, Lng: {}", 
            update.tripId(), update.latitude(), update.longitude());

        // 1. Instantly cache current position in Redis
        geospatialService.updateLivePosition(update.tripId(), update.latitude(), update.longitude());

        // 2. Fetch target Trip metadata from database
        Trip trip = tripRepository.findById(update.tripId()).orElse(null);
        if (trip == null) {
            log.warn("Trip ID {} not found in database. Skipping route validation.", update.tripId());
            return;
        }

        // 3. Engine 1: Deviation Verification
        boolean isDeviated = false;
        String cachedPolyline = geospatialService.getCachedPolyline(update.tripId());
        
        // Fallback to database polyline if cache missed
        if (cachedPolyline == null && trip.getRoutePolyline() != null) {
            cachedPolyline = trip.getRoutePolyline();
            geospatialService.cacheRoutePolyline(update.tripId(), cachedPolyline);
        }

        if (cachedPolyline != null && !cachedPolyline.isBlank()) {
            List<Coordinate> routeNodes = GeoMathUtils.decodePolyline(cachedPolyline);
            Coordinate currentPos = new Coordinate(update.latitude(), update.longitude());
            
            double crossTrackDistanceKm = GeoMathUtils.calculateCrossTrackDistance(currentPos, routeNodes);

            if (crossTrackDistanceKm > ALLOWED_DEVIATION_RADIUS_KM) {
                isDeviated = true;
                log.error("ALERT: Route Deviation Detected! TripID: {} is {} meters off-route!",
                    update.tripId(), Math.round(crossTrackDistanceKm * 1000));

                // Update parent trip status in Postgres if not already flagged
                if (trip.getStatus() != Trip.TripStatus.DEVIATED) {
                    trip.setStatus(Trip.TripStatus.DEVIATED);
                    tripRepository.save(trip);
                }

                // Dispatch high-priority emergency message to passenger notification queue
                rabbitTemplate.convertAndSend(
                    RabbitMQConfig.EXCHANGE_NAME,
                    RabbitMQConfig.NOTIFICATION_ROUTING_KEY,
                    "EMERGENCY_ALERT: Route deviation detected for trip " + update.tripId()
                );
            }
        }

        // 4. Record append-only audit trail log in Postgres
        TripLog tripLog = new TripLog();
        tripLog.setTripId(update.tripId());
        tripLog.setLatitude(update.latitude());
        tripLog.setLongitude(update.longitude());
        tripLog.setRouteDeviated(isDeviated);
        tripLogRepository.save(tripLog);
    }
}