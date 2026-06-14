package com.sentinelroute.backend.infra;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    // Exchange Name
    public static final String EXCHANGE_NAME = "sentinel.exchange";

    // Queue Names
    public static final String TELEMETRY_QUEUE = "route-checking-queue";
    public static final String NOTIFICATION_QUEUE = "passenger-notification-queue";

    // Routing Keys
    public static final String TELEMETRY_ROUTING_KEY = "gps.telemetry";
    public static final String NOTIFICATION_ROUTING_KEY = "alert.passenger";

    @Bean
    public DirectExchange sentinelExchange() {
        return new DirectExchange(EXCHANGE_NAME);
    }
    
    @Bean
    public Queue telemetryQueue() {
        // durable = true retains messages on disk even if the broker container restarts
        return new Queue(TELEMETRY_QUEUE, true);
    }

    @Bean
    public Queue notificationQueue() {
        return new Queue(NOTIFICATION_QUEUE, true);
    }

    @Bean
    public Binding telemetryBinding(Queue telemetryQueue, DirectExchange sentinelExchange) {
        return BindingBuilder.bind(telemetryQueue).to(sentinelExchange).with(TELEMETRY_ROUTING_KEY);
    }

    @Bean
    public Binding notificationBinding(Queue notificationQueue, DirectExchange sentinelExchange) {
        return BindingBuilder.bind(notificationQueue).to(sentinelExchange).with(NOTIFICATION_ROUTING_KEY);
    }

}
