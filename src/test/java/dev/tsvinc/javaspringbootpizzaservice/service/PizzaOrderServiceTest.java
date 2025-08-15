package dev.tsvinc.javaspringbootpizzaservice.service;

import dev.tsvinc.javaspringbootpizzaservice.model.OrderStatus;
import dev.tsvinc.javaspringbootpizzaservice.model.PizzaOrder;
import dev.tsvinc.javaspringbootpizzaservice.repository.PizzaOrderRepository;
import dev.tsvinc.javaspringbootpizzaservice.repository.PizzaRepository;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.containers.RabbitMQContainer;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.LocalDateTime;

@DataJpaTest
@Import({PizzaOrderService.class}) // Importing the service for dependency injection
public class PizzaOrderServiceTest {

    private static PostgreSQLContainer<?> postgresContainer;
    private static RabbitMQContainer rabbitMQContainer;

    @Autowired
    private PizzaOrderRepository orderRepository;

    @MockitoBean
    private PizzaRepository pizzaRepository;

    @MockitoBean
    private OrderEventPublisher eventPublisher;

    @BeforeAll
    public static void setUpContainers() {
        // Start PostgreSQL container
        postgresContainer = new PostgreSQLContainer<>("postgres:15")
                .withDatabaseName("testdb")
                .withUsername("testuser")
                .withPassword("testpassword");
        postgresContainer.start();

        // Start RabbitMQ container
        rabbitMQContainer = new RabbitMQContainer("rabbitmq:3.9-management")
                .withExposedPorts(5672, 15672);
        rabbitMQContainer.start();

        System.setProperty("spring.datasource.url", postgresContainer.getJdbcUrl());
        System.setProperty("spring.datasource.username", postgresContainer.getUsername());
        System.setProperty("spring.datasource.password", postgresContainer.getPassword());
        System.setProperty("spring.rabbitmq.host", rabbitMQContainer.getHost());
        System.setProperty("spring.rabbitmq.port", rabbitMQContainer.getAmqpPort().toString());
    }

    @AfterAll
    public static void tearDownContainers() {
        postgresContainer.stop();
        rabbitMQContainer.stop();
    }

    @Test
    public void createOrder_withValidInputs_shouldCreateOrder() {
        String customerName = "John Doe";
        Long pizzaId = 1L;
        int quantity = 3;
        LocalDateTime mockTime = LocalDateTime.now();

        PizzaOrderService pizzaOrderService = new PizzaOrderService(orderRepository, pizzaRepository, eventPublisher, null);

        PizzaOrder mockPizzaOrder = new PizzaOrder( null,customerName, pizzaId, quantity, OrderStatus.NEW, mockTime);
        mockPizzaOrder.setUpdatedAt(mockTime);

        Mockito.when(pizzaRepository.findById(pizzaId)).thenReturn(Mono.just(mockPizzaOrder));
        Mockito.when(orderRepository.save(Mockito.any())).thenAnswer(invocation -> {
            PizzaOrder savedOrder = invocation.getArgument(0, PizzaOrder.class);
            savedOrder.setId(1L);
            return savedOrder;
        });

        Mono<PizzaOrder> result = pizzaOrderService.createOrder(customerName, pizzaId, quantity);

        StepVerifier.create(result)
                .expectNextMatches(order -> order.getId() != null &&
                        order.getCustomerName().equals(customerName) &&
                        order.getPizzaId().equals(pizzaId) &&
                        order.getQuantity() == quantity &&
                        order.getStatus() == OrderStatus.NEW &&
                        order.getOrderTime().equals(mockTime))
                .verifyComplete();

        Mockito.verify(eventPublisher, Mockito.times(1)).publishOrderCreatedEvent(Mockito.any());
    }

    @Test
    public void createOrder_withNonExistentPizza_shouldThrowException() {
        String customerName = "Jane Smith";
        Long pizzaId = 99L;
        int quantity = 1;

        PizzaOrderService pizzaOrderService = new PizzaOrderService(orderRepository, pizzaRepository, eventPublisher, null);

        Mockito.when(pizzaRepository.findById(pizzaId)).thenReturn(Mono.empty());

        Mono<PizzaOrder> result = pizzaOrderService.createOrder(customerName, pizzaId, quantity);

        StepVerifier.create(result)
                .expectErrorMatches(error -> error instanceof IllegalArgumentException &&
                        error.getMessage().equals("Pizza not found"))
                .verify();

        Mockito.verify(eventPublisher, Mockito.never()).publishOrderCreatedEvent(Mockito.any());
    }

    @Test
    public void createOrder_withInvalidQuantity_shouldNotSave() {
        String customerName = "Alex Johnson";
        Long pizzaId = 2L;
        int quantity = -1;

        PizzaOrderService pizzaOrderService = new PizzaOrderService(orderRepository, pizzaRepository, eventPublisher, null);

        PizzaOrder mockPizzaOrder = new PizzaOrder();

        Mockito.when(pizzaRepository.findById(pizzaId)).thenReturn(Mono.just(mockPizzaOrder));

        Mono<PizzaOrder> result = pizzaOrderService.createOrder(customerName, pizzaId, quantity);

        StepVerifier.create(result)
                .expectErrorMatches(error -> error instanceof IllegalArgumentException)
                .verify();

        Mockito.verify(eventPublisher, Mockito.never()).publishOrderCreatedEvent(Mockito.any());
    }
}