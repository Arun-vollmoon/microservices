package com.example.notificationservice.dto;

import lombok.Data;

import java.io.Serializable;

@Data

public class UserCreatedEvent {
        private Long userId;
    private String username;
    private String email;
}
