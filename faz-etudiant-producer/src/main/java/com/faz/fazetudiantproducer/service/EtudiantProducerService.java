package com.faz.fazetudiantproducer.service;

import com.faz.fazetudiantproducer.dto.EtudiantMessage;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class EtudiantProducerService {

    private final RabbitTemplate rabbitTemplate;
    private final String exchange;
    private final String routingKey;

    public EtudiantProducerService(RabbitTemplate rabbitTemplate,
                                   @Value("${faz.rabbit.exchange}") String exchange,
                                   @Value("${faz.rabbit.routing-key}") String routingKey) {
        this.rabbitTemplate = rabbitTemplate;
        this.exchange = exchange;
        this.routingKey = routingKey;
    }

    public void publier(EtudiantMessage etudiant) {
        rabbitTemplate.convertAndSend(exchange, routingKey, etudiant);
    }
}