package dev.tsvinc.javaspringbootpizzaservice.service;

import dev.tsvinc.javaspringbootpizzaservice.model.OrderStatus;
import dev.tsvinc.javaspringbootpizzaservice.model.PizzaOrder;
import dev.tsvinc.javaspringbootpizzaservice.repository.PizzaOrderRepository;
import dev.tsvinc.javaspringbootpizzaservice.repository.PizzaRepository;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;

@Service
public class PizzaOrderService {

    private final PizzaOrderRepository orderRepository;
    private final PizzaRepository pizzaRepository;
    private final OrderEventPublisher eventPublisher;
    private final Counter pizzaOrderCounter;

    public PizzaOrderService(PizzaOrderRepository orderRepository,
                             PizzaRepository pizzaRepository,
                             OrderEventPublisher eventPublisher,
                             MeterRegistry meterRegistry) {
        this.orderRepository = orderRepository;
        this.pizzaRepository = pizzaRepository;
        this.eventPublisher = eventPublisher;
        this.pizzaOrderCounter = meterRegistry != null
                ? Counter.builder("pizza.orders").description("Number of pizza orders").register(meterRegistry)
                : null;
    }

    public Mono<PizzaOrder> createOrder(String customerName, Long pizzaId, int quantity) {
        if (quantity <= 0) {
            return Mono.error(new IllegalArgumentException("Quantity must be positive"));
        }
        return pizzaRepository.findById(pizzaId)
                .switchIfEmpty(Mono.error(new IllegalArgumentException("Pizza not found")))
                .flatMap(pizza -> {
                    PizzaOrder order = new PizzaOrder();
                    order.setCustomerName(customerName);
                    order.setPizzaId(pizzaId);
                    order.setQuantity(quantity);
                    order.setStatus(OrderStatus.NEW);
                    var now = LocalDateTime.now();
                    order.setOrderTime(now);
                    order.setUpdatedAt(now);
                    return orderRepository.save(order);
                })
                .doOnSuccess(order -> {
                    if (pizzaOrderCounter != null) {
                        pizzaOrderCounter.increment();
                    }
                    eventPublisher.publishOrderCreatedEvent(order);
                });
    }

    public Mono<PizzaOrder> getOrder(Long orderId) {
        return orderRepository.findById(orderId);
    }

    public Mono<PizzaOrder> advanceStatus(Long orderId) {
        return orderRepository.findById(orderId)
                .switchIfEmpty(Mono.error(new IllegalArgumentException("Order not found")))
                .flatMap(order -> {
                    OrderStatus next = nextStatus(order.getStatus());
                    if (next == null) {
                        return Mono.just(order);
                    }
                    order.setStatus(next);
                    order.setUpdatedAt(LocalDateTime.now());
                    return orderRepository.save(order);
                });
    }

    public Mono<PizzaOrder> cancelOrder(Long orderId) {
        return orderRepository.findById(orderId)
                .switchIfEmpty(Mono.error(new IllegalArgumentException("Order not found")))
                .flatMap(order -> {
                    order.setStatus(OrderStatus.CANCELLED);
                    order.setUpdatedAt(LocalDateTime.now());
                    return orderRepository.save(order);
                });
    }

    private OrderStatus nextStatus(OrderStatus current) {
        if (current == null) return OrderStatus.NEW;
        return switch (current) {
            case NEW -> OrderStatus.PREPARING;
            case PREPARING -> OrderStatus.BAKING;
            case BAKING -> OrderStatus.READY;
            case READY -> OrderStatus.DELIVERED;
            default -> null;
        };
    }
}
