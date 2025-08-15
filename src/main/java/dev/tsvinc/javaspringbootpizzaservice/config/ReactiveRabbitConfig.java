package dev.tsvinc.javaspringbootpizzaservice.config;

import com.rabbitmq.client.Connection;
import com.rabbitmq.client.ConnectionFactory;
import com.rabbitmq.client.Delivery;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.AmqpAdmin;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.rabbitmq.RabbitFlux;
import reactor.rabbitmq.Receiver;
import reactor.rabbitmq.ReceiverOptions;
import reactor.rabbitmq.Sender;
import reactor.rabbitmq.SenderOptions;

@Configuration
@org.springframework.boot.autoconfigure.condition.ConditionalOnProperty(name = "app.messaging.enabled", havingValue = "true", matchIfMissing = false)
public class ReactiveRabbitConfig {

    private static final Logger LOGGER = LoggerFactory.getLogger(ReactiveRabbitConfig.class);
    private final Mono<Connection> connectionMono;
    private final AmqpAdmin amqpAdmin;

    @Value("${app.messaging.exchange}")
    private String exchange;

    @Value("${app.messaging.queue}")
    private String queue;

    @Value("${app.messaging.routing-key}")
    private String routingKey;

    public ReactiveRabbitConfig(Mono<Connection> connectionMono, AmqpAdmin amqpAdmin) {
        this.connectionMono = connectionMono;
        this.amqpAdmin = amqpAdmin;
    }


    @Bean()
    Mono<Connection> connectionMono(
            @Value("${spring.rabbitmq.host:localhost}") String host,
            @Value("${spring.rabbitmq.port:5672}") int port,
            @Value("${spring.rabbitmq.username:guest}") String username,
            @Value("${spring.rabbitmq.password:guest}") String password) {
        ConnectionFactory cf = new ConnectionFactory();
        cf.setHost(host);
        cf.setPort(port);
        cf.setUsername(username);
        cf.setPassword(password);
        return Mono.fromCallable(() -> cf.newConnection("reactor-rabbit")).cache();

    }

    @Bean
    Sender sender(Mono<Connection> connectionMono) {
        return RabbitFlux.createSender(new SenderOptions().connectionMono(connectionMono));
    }

    @Bean
    Receiver receiver(Mono<Connection> connectionMono) {
        return RabbitFlux.createReceiver(new ReceiverOptions().connectionMono(connectionMono));
    }

    @Bean
    Flux<Delivery> deliveryFlux(Receiver receiver) {
        return receiver.consumeNoAck(queue);
    }

    @PostConstruct
    public void init() {
        Queue messageQueue = new Queue(queue, false, false, true);
        amqpAdmin.declareQueue(messageQueue);
        DirectExchange directExchange = new DirectExchange(exchange, false, false);
        amqpAdmin.declareExchange(directExchange);
        Binding binding = new Binding(queue, Binding.DestinationType.QUEUE, exchange, routingKey, null);
        amqpAdmin.declareBinding(binding);
    }

    @PreDestroy
    public void close() throws Exception {
        try (Connection block = connectionMono.block()) {
            if (block == null) {
                LOGGER.warn("Connection is null");
            }
        }
    }
}
