package com.example.userservice.controller;

import com.example.userservice.dto.UserResponse;
import com.example.userservice.dto.LoginRequest;
import com.example.userservice.dto.AuthResponse;
import com.example.userservice.entity.UserEntity;
import com.example.userservice.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/users")
@SecurityRequirement(name = "bearerAuth")
public class UserController {
    @Autowired
    private UserService userService;

    @PostMapping
    public UserEntity createUser(@RequestBody UserEntity user){
        return userService.createUser(user);
    }
    @GetMapping
    public List<UserEntity> getAllUser(){
        return userService.getAllUser();
    }
    @GetMapping("/{userId}")
    public UserEntity getUserById(@PathVariable Long userId){
        return userService.getUserById(userId);
    }
    @GetMapping("/details/{userId}")
    public UserResponse getDetails(@PathVariable Long userId){
        return userService.getDetails(userId);
    }
    @PutMapping("{userId}")
    public UserEntity updateUser(@PathVariable Long userId , @RequestBody UserEntity User){
        return userService.updateUser(userId,User);
    }
    @DeleteMapping("/{userId}")
    public String deleteUser(@PathVariable Long userId){
        userService.deleteUser(userId);
        return "deleted successfully";
    }
    @GetMapping("/bulkhead")
    public void loopgetDetails(){
        userService.loopgetDetails();
    }
}
