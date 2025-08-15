package dev.tsvinc.javaspringbootpizzaservice.repository;

import dev.tsvinc.javaspringbootpizzaservice.model.PizzaOrder;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PizzaOrderRepository extends ReactiveCrudRepository<PizzaOrder, Long> {
}
