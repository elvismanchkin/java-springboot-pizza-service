package dev.tsvinc.javaspringbootpizzaservice.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.tsvinc.javaspringbootpizzaservice.model.PizzaOrder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import reactor.rabbitmq.OutboundMessage;
import reactor.rabbitmq.Sender;

import java.util.Optional;

@Service
public class OrderEventPublisher {

    private static final Logger logger = LoggerFactory.getLogger(OrderEventPublisher.class);

    private final Optional<Sender> sender;
    private final ObjectMapper objectMapper;
    private final String exchange;
    private final String routingKey;

    public OrderEventPublisher(Optional<Sender> sender,
                               ObjectMapper objectMapper,
                               @Value("${app.messaging.exchange:pizza.orders.exchange}") String exchange,
                               @Value("${app.messaging.routing-key:pizza.order.created}") String routingKey) {
        this.sender = sender;
        this.objectMapper = objectMapper;
        this.exchange = exchange;
        this.routingKey = routingKey;
    }

    public void publishOrderCreatedEvent(PizzaOrder order) {
        if (sender.isEmpty()) {
            logger.debug("No Sender bean available, skipping publish for order id: {}", order.getId());
            return;
        }
        logger.info("Publishing order created event for order id: {}", order.getId());
        byte[] payload;
        try {
            payload = objectMapper.writeValueAsBytes(order);
        } catch (JsonProcessingException e) {
            logger.warn("Failed to serialize order event: {}", e.getMessage());
            return;
        }
        OutboundMessage message = new OutboundMessage(exchange, routingKey, payload);
        sender.get().send(Mono.just(message))
                .doOnError(ex -> logger.warn("Failed to publish order created event: {}", ex.getMessage()))
                .onErrorResume(ex -> Mono.empty())
                .subscribe();
    }
}
