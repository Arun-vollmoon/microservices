package com.example.userservice.dto;

import lombok.Data;

@Data
public class UserResponse {
    private Long userId;
    private String firstName;
    private String lastName;
    private String email;

    private AccountDTO accountDTO;
}
