package dev.tsvinc.javaspringbootpizzaservice;

import dev.tsvinc.javaspringbootpizzaservice.controller.dto.CreateOrderRequest;
import dev.tsvinc.javaspringbootpizzaservice.controller.dto.CreateOrderResponse;
import dev.tsvinc.javaspringbootpizzaservice.model.OrderStatus;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Testcontainers;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
class PizzaOrderIntegrationTest {

    static final PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:17-alpine")
            .withDatabaseName("pizza_db")
            .withUsername("user")
            .withPassword("password");

    static {
        postgres.start();
    }

    @DynamicPropertySource
    static void registerProps(DynamicPropertyRegistry registry) {
        String r2dbcUrl = String.format("r2dbc:postgresql://%s:%d/%s",
                postgres.getHost(), postgres.getMappedPort(5432), postgres.getDatabaseName());
        registry.add("spring.r2dbc.url", () -> r2dbcUrl);
        registry.add("spring.r2dbc.username", postgres::getUsername);
        registry.add("spring.r2dbc.password", postgres::getPassword);
        // Use JDBC for schema initialization
        registry.add("spring.sql.init.mode", () -> "always");
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @LocalServerPort
    int port;

    @Autowired
    private WebTestClient webTestClient;

    @Test
    void createAdvanceAndCancelOrder() {
        // create order
        var req = new CreateOrderRequest("Alice", 1L, 2);
        Long orderId = webTestClient.post()
                .uri("/api/orders")
                .bodyValue(req)
                .exchange()
                .expectStatus().isCreated()
                .expectBody(CreateOrderResponse.class)
                .returnResult().getResponseBody().orderId();

        // verify initial status
        webTestClient.get().uri("/api/orders/" + orderId)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.status").isEqualTo(OrderStatus.NEW.name());

        // advance
        webTestClient.post()
                .uri("/api/orders/" + orderId + "/advance")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.status").isEqualTo(OrderStatus.PREPARING.name());

        // cancel
        webTestClient.post()
                .uri("/api/orders/" + orderId + "/cancel")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.status").isEqualTo(OrderStatus.CANCELLED.name());

        // metrics endpoint available at /metrics
        webTestClient.get().uri("/metrics")
                .exchange()
                .expectStatus().isOk();
    }
}
