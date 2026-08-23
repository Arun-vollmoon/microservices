package com.example.notificationservice.service;

import com.example.notificationservice.RabbitMQConfig;
import com.example.notificationservice.dto.UserCreatedEvent;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

@Service
public class NotificationService {

    @RabbitListener(queues = RabbitMQConfig.QUEUE_NAME)
    public void sendUserCreatedNotification(UserCreatedEvent userCreatedEvent) {
        System.out.println("Notification sent to " + userCreatedEvent.getEmail()
                + " for user " + userCreatedEvent.getUsername());
    }
}
