package com.example.userservice.security;

import com.example.userservice.entity.UserEntity;
import com.example.userservice.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class AdminBootstrapConfig {
    @Bean
    CommandLineRunner bootstrapAdmin(UserRepository users, PasswordEncoder encoder,
            @Value("${security.bootstrap-admin.email}") String email,
            @Value("${security.bootstrap-admin.password}") String password) {
        return args -> {
            if (!email.isBlank() && !password.isBlank() && users.findByEmail(email).isEmpty()) {
                UserEntity admin = new UserEntity();
                admin.setFirstName("System");
                admin.setLastName("Administrator");
                admin.setEmail(email);
                admin.setPassword(encoder.encode(password));
                admin.setRole("ADMIN");
                users.save(admin);
            }
        };
    }
}
