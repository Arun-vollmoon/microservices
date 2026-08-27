package com.example.notificationservice.service;

import com.example.notificationservice.dto.AccountCreatedEvent;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class AccountKafkaConsumer {

    @KafkaListener(topics = "account-created")
    public void consume(AccountCreatedEvent event) {
        System.out.println("New account created");
        System.out.println("Account ID: " + event.getAccountId());
        System.out.println("Account Number: " + event.getAccountNumber());
        System.out.println("Balance: " + event.getBalance());
        System.out.println("User ID: " + event.getUserId());
    }
}
