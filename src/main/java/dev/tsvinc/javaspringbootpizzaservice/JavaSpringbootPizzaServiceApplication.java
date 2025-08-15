package dev.tsvinc.javaspringbootpizzaservice;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import reactor.core.publisher.Hooks;

@SpringBootApplication
@OpenAPIDefinition(info = @Info(title = "Reactive Pizza Service", version = "1.0", description = "API for ordering pizzas"))
public class JavaSpringbootPizzaServiceApplication {

    public static void main(String[] args) {
        Hooks.enableAutomaticContextPropagation();
        SpringApplication.run(JavaSpringbootPizzaServiceApplication.class, args);
    }

}
