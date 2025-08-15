//package dev.tsvinc.javaspringbootpizzaservice.config;
//
//import org.springframework.amqp.core.Binding;
//import org.springframework.amqp.core.BindingBuilder;
//import org.springframework.amqp.core.Queue;
//import org.springframework.amqp.core.TopicExchange;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//
//@Configuration
//public class RabbitMQConfig {
//
//    @Value("${app.messaging.exchange}")
//    private String exchange;
//
//    @Value("${app.messaging.queue}")
//    private String queue;
//
//    @Value("${app.messaging.routing-key}")
//    private String routingKey;
//
//    @Bean
//    public Queue queue() {
//        return new Queue(queue, false);
//    }
//
//    @Bean
//    public TopicExchange exchange() {
//        return new TopicExchange(exchange);
//    }
//
//    @Bean
//    public Binding binding(Queue queue, TopicExchange exchange) {
//        return BindingBuilder.bind(queue).to(exchange).with(routingKey);
//    }
//}
//
//
