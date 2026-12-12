package com.faz.fazetudiantproducer.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.ExchangeBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

    @Value("${faz.rabbit.exchange}")
    private String exchange;

    @Value("${faz.rabbit.queue}")
    private String queue;

    @Value("${faz.rabbit.routing-key}")
    private String routingKey;

    @Bean
    public DirectExchange etudiantExchange() {
        return ExchangeBuilder.directExchange(exchange).durable(true).build();
    }

    @Bean
    public Queue etudiantQueue() {
        return QueueBuilder.durable(queue).build();
    }

    @Bean
    public Binding etudiantBinding() {
        return BindingBuilder.bind(etudiantQueue()).to(etudiantExchange()).with(routingKey);
    }

    @Bean
    public MessageConverter jsonConverter() {
        return new Jackson2JsonMessageConverter();
    }
}