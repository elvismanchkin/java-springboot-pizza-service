package dev.tsvinc.javaspringbootpizzaservice.controller.dto;

public record CreateOrderRequest(String customerName, Long pizzaId, int quantity) {
}

