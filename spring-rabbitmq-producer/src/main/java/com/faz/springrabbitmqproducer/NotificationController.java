package com.faz.springrabbitmqproducer;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.UUID;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final RabbitTemplate rabbitTemplate;

    public NotificationController(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    @PostMapping("/envoyer")
    public String envoyer(@RequestBody Notification notification) {
        notification.setId(UUID.randomUUID().toString());
        notification.setDateEnvoi(LocalDateTime.now());
        rabbitTemplate.convertAndSend(
                NotificationConfig.EXCHANGE,
                NotificationConfig.ROUTING_KEY,
                notification);
        return "Notification envoyée par Faz : " + notification.getId();
    }
}