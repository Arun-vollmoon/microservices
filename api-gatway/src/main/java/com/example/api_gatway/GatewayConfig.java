package com.example.api_gatway;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GatewayConfig {

    @Bean
    public RouteLocator gatewayRoutes(RouteLocatorBuilder builder) {

        return builder.routes()

                .route("user-service", route -> route
                        .path("/users/**","/auth/**")
                        .uri("lb://USER-SERVICE"))

                .route("account-service", route -> route
                        .path("/accounts/**")
                        .uri("lb://ACCOUNT-SERVICE"))

                .build();
    }
}