package com.example.notificationservice.service;

import com.example.notificationservice.dto.UserCreatedEvent;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

@Service
public class UserRabbitMQService {

    @RabbitListener(queues = "user-created-queue")
    public void sendUserCreatedNotification(UserCreatedEvent userCreatedEvent) {
        System.out.println("Notification sent to " + userCreatedEvent.getEmail()
                + " for user " + userCreatedEvent.getUsername());
    }
}