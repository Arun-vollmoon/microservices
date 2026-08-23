package com.example.userservice.Event;

import lombok.Data;

@Data
public class UserCreatedEvent {

    private Long userId;
    private String username;
    private String email;

}
