package com.faz.springrabbitmqconsumer;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class NotificationListener {

    @RabbitListener(queues = NotificationConfig.QUEUE)
    public void recevoir(Notification notification) {
        System.out.println(">>> [Consumer Faz] Notification reçue : " + notification);
    }
}