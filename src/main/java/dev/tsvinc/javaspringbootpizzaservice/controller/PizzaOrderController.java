package dev.tsvinc.javaspringbootpizzaservice.controller;

import dev.tsvinc.javaspringbootpizzaservice.controller.dto.CreateOrderRequest;
import dev.tsvinc.javaspringbootpizzaservice.controller.dto.CreateOrderResponse;
import dev.tsvinc.javaspringbootpizzaservice.model.PizzaOrder;
import dev.tsvinc.javaspringbootpizzaservice.service.PizzaOrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/orders")
public class PizzaOrderController {

    private final PizzaOrderService orderService;

    public PizzaOrderController(PizzaOrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a new pizza order")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Order created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input")
    })
    public Mono<CreateOrderResponse> createOrder(@RequestBody CreateOrderRequest request) {
        return orderService.createOrder(request.customerName(), request.pizzaId(), request.quantity())
                .map(order -> new CreateOrderResponse(order.getId(), order.getStatus().toString()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get an order by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Found the order"),
            @ApiResponse(responseCode = "404", description = "Order not found")
    })
    public Mono<PizzaOrder> getOrder(@PathVariable Long id) {
        return orderService.getOrder(id);
    }

    @PostMapping("/{id}/advance")
    @Operation(summary = "Advance order status")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Order advanced"),
            @ApiResponse(responseCode = "404", description = "Order not found")
    })
    public Mono<PizzaOrder> advance(@PathVariable Long id) {
        return orderService.advanceStatus(id);
    }

    @PostMapping("/{id}/cancel")
    @Operation(summary = "Cancel order")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Order cancelled"),
            @ApiResponse(responseCode = "404", description = "Order not found")
    })
    public Mono<PizzaOrder> cancel(@PathVariable Long id) {
        return orderService.cancelOrder(id);
    }
}
