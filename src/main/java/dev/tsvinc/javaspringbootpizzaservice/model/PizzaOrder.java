package dev.tsvinc.javaspringbootpizzaservice.model;


import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDateTime;
import java.util.Objects;

@Table("pizza_order")
public class PizzaOrder {

    @Id
    private Long id;
    private String customerName;
    private Long pizzaId;
    private int quantity;
    private OrderStatus status;
    private LocalDateTime orderTime;
    private LocalDateTime updatedAt;

    public PizzaOrder() {
    }

    public PizzaOrder(String customerName, Long pizzaId, int quantity, OrderStatus status, LocalDateTime orderTime, LocalDateTime updatedAt) {
        this.customerName = customerName;
        this.pizzaId = pizzaId;
        this.quantity = quantity;
        this.status = status;
        this.orderTime = orderTime;
        this.updatedAt = updatedAt;
    }

    public PizzaOrder(Long id, String customerName, Long pizzaId, int quantity, OrderStatus status, LocalDateTime orderTime) {
        this.id = id;
        this.customerName = customerName;
        this.pizzaId = pizzaId;
        this.quantity = quantity;
        this.status = status;
        this.orderTime = orderTime;
    }


    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public Long getPizzaId() {
        return pizzaId;
    }

    public void setPizzaId(Long pizzaId) {
        this.pizzaId = pizzaId;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public void setStatus(OrderStatus status) {
        this.status = status;
    }

    public LocalDateTime getOrderTime() {
        return orderTime;
    }

    public void setOrderTime(LocalDateTime orderTime) {
        this.orderTime = orderTime;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        PizzaOrder that = (PizzaOrder) o;
        return quantity == that.quantity && Objects.equals(id, that.id) && Objects.equals(customerName, that.customerName) && Objects.equals(pizzaId, that.pizzaId) && status == that.status && Objects.equals(orderTime, that.orderTime) && Objects.equals(updatedAt, that.updatedAt);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, customerName, pizzaId, quantity, status, orderTime, updatedAt);
    }

    @Override
    public String toString() {
        return "PizzaOrder{" +
                "id=" + id +
                ", customerName='" + customerName + '\'' +
                ", pizzaId=" + pizzaId +
                ", quantity=" + quantity +
                ", status=" + status +
                ", orderTime=" + orderTime +
                ", updatedAt=" + updatedAt +
                '}';
    }
}
