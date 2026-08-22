package com.example.userservice.service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
public class BulkheadTest {

    public static void main(String[] args) {

        String url = "http://localhost:8080/users/details/1";

        HttpClient client = HttpClient.newHttpClient();

        List<CompletableFuture<Void>> futures = new ArrayList<>();

        System.out.println("Sending 5 requests simultaneously...\n");

        for (int i = 1; i <= 5; i++) {

            int requestNumber = i;

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .GET()
                    .build();

            CompletableFuture<Void> future = client
                    .sendAsync(
                            request,
                            HttpResponse.BodyHandlers.ofString()
                    )
                    .thenAccept(response -> {

                        System.out.println("Request " + requestNumber +" -> Status: " +response.statusCode()
                        );

                        System.out.println("Response: " + response.body());

                        System.out.println("----------------------------");
                    })
                    .exceptionally(error -> {

                        System.out.println("Request " + requestNumber +" -> Failed: " +error.getMessage());
                        return null;
                    });
            futures.add(future);
        }
        CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();
        System.out.println("\nAll 5 requests completed.");
    }
}
