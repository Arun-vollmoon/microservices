package com.example.notificationservice.dto;

public record AccountCreatedEvent(
        Long accountId,
        String accountNumber,
        Double balance,
        Long userId
) {
}