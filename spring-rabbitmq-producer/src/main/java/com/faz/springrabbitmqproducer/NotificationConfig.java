package com.faz.springrabbitmqproducer;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class NotificationConfig {

    public static final String QUEUE = "faz.notif.queue";
    public static final String EXCHANGE = "faz.notif.exchange";
    public static final String ROUTING_KEY = "faz.notif.key";

    @Bean
    public Queue notifQueue() {
        return new Queue(QUEUE, true);
    }

    @Bean
    public TopicExchange notifExchange() {
        return new TopicExchange(EXCHANGE);
    }

    @Bean
    public Binding notifBinding(Queue notifQueue, TopicExchange notifExchange) {
        return BindingBuilder.bind(notifQueue).to(notifExchange).with(ROUTING_KEY);
    }

    // Spring Boot l'utilise automatiquement dans le RabbitTemplate
    @Bean
    public MessageConverter jsonConverter() {
        return new Jackson2JsonMessageConverter();
    }
}