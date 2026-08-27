package com.example.notificationservice.dto;

import lombok.Data;

@Data
public class AccountCreatedEvent{
        Long accountId;
        String accountNumber;
        Double balance;
        Long userId;
}