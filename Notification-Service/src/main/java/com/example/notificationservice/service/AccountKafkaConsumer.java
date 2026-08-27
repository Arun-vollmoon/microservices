package com.example.notificationservice.service;

import com.example.notificationservice.dto.AccountCreatedEvent;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class AccountKafkaConsumer {

    @KafkaListener(
            topics = "account-created",
            groupId = "notification-group"
    )
    public void consume(AccountCreatedEvent event) {


        System.out.println("New account created");
        System.out.println("Account ID: " + event.accountId());
        System.out.println("Account Number: " + event.accountNumber());
        System.out.println("Balance: " + event.balance());
        System.out.println("User ID: " + event.userId());
    }
}
