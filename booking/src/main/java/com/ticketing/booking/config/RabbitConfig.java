package com.ticketing.booking.config;

import org.springframework.context.annotation.*;
import org.springframework.amqp.core.*;

@Configuration
public class RabbitConfig {

    @Bean
    public FanoutExchange exchange() {
        return new FanoutExchange("booking.exchange");
    }

    @Bean
    public Queue notifQueue() {
        return new Queue("notif.queue");
    }

    @Bean
    public Binding binding(Queue notifQueue, FanoutExchange exchange) {
        return BindingBuilder.bind(notifQueue).to(exchange);
    }
}