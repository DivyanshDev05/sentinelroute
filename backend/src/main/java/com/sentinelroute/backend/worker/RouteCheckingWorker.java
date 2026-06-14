package com.sentinelroute.backend.worker;

import com.sentinelroute.backend.dto.LocationUpdateDTO;
import com.sentinelroute.backend.infra.RabbitMQConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class RouteCheckingWorker {

    private static final Logger log = LoggerFactory.getLogger(RouteCheckingWorker.class);

    // This annotation instructs Spring to run this method in a separate thread pool background loop
    @RabbitListener(queues = RabbitMQConfig.TELEMETRY_QUEUE)
    public void processLocationUpdate(LocationUpdateDTO update) {
        log.info("Received Telemetry Packet via RabbitMQ -> TripID: {}, Lat: {}, Lng: {}", 
            update.tripId(), 
            update.latitude(), 
            update.longitude()
        );

        // TODO: Compute Cross-Track Distance against the Polyline
        // TODO: Compute Haversine Distance against Destination
    }
}
