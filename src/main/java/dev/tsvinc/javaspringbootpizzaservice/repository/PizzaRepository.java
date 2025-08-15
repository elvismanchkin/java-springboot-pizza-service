package dev.tsvinc.javaspringbootpizzaservice.repository;

import dev.tsvinc.javaspringbootpizzaservice.model.Pizza;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PizzaRepository extends ReactiveCrudRepository<Pizza, Long> {
}