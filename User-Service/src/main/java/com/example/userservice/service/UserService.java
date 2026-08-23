package com.example.userservice.service;

import com.example.userservice.dto.AccountDTO;
import com.example.userservice.dto.UserResponse;
import com.example.userservice.dto.LoginRequest;
import com.example.userservice.dto.AuthResponse;
import com.example.userservice.entity.UserEntity;
import com.example.userservice.fegin.AccountClient;
import com.example.userservice.repository.UserRepository;
import io.github.resilience4j.bulkhead.annotation.Bulkhead;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import io.github.resilience4j.retry.annotation.Retry;
import io.github.resilience4j.timelimiter.annotation.TimeLimiter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;
import com.example.userservice.security.JwtService;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

@Service
public class UserService {
    @Autowired
    private AccountClient accountClient;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private JwtService jwtService;

    public UserEntity createUser(UserEntity user) {
        if (userRepository.findByEmail(user.getEmail()).isPresent()) {
            throw new IllegalArgumentException("Email is already registered");
        }
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setRole("USER");
        return userRepository.save(user);
    }

    public AuthResponse login(LoginRequest request) {
        UserEntity user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new IllegalArgumentException("Invalid email or password"));
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new IllegalArgumentException("Invalid email or password");
        }
        return new AuthResponse(jwtService.generateToken(user), "Bearer", user.getUserId(), user.getRole());
    }

    public List<UserEntity> getAllUser() {
        return userRepository.findAll();
    }

    public UserEntity getUserById(Long userId) {
        return userRepository.findById(userId).orElse(null);
    }

//   @Retry(name = "accountService", fallbackMethod = "getFallBackMethod")
// @CircuitBreaker(name = "accountService",fallbackMethod = "getFallBackMethod")
@RateLimiter(name = "accountService",fallbackMethod = "getFallBackMethod")
//@Bulkhead( name = "accountService",type = Bulkhead.Type.SEMAPHORE,fallbackMethod = "getFallBackMethod")
public UserResponse getDetails(Long userId) {

    System.out.println("normal start: "+ java.time.LocalDateTime.now());

   /* try {
        Thread.sleep(5000);
    } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
    }
*/
    UserEntity user = getUserById(userId);

    UserResponse userResponse = new UserResponse();
    userResponse.setUserId(userId);
    userResponse.setFirstName(user.getFirstName());
    userResponse.setLastName(user.getLastName());
    userResponse.setEmail(user.getEmail());

    AccountDTO accountDTO = accountClient.getById(userId);
    userResponse.setAccountDTO(accountDTO);

    return userResponse;
}
    public UserResponse getFallBackMethod(Long userId, Exception e) {

        System.out.println("BULKHEAD FALLBACK: "+java.time.LocalDateTime.now() );

        UserEntity user = getUserById(userId);

        UserResponse userResponse = new UserResponse();
        userResponse.setUserId(userId);
        userResponse.setFirstName(user.getFirstName());
        userResponse.setLastName(user.getLastName());
        userResponse.setEmail(user.getEmail());

        userResponse.setAccountDTO(null);

        return userResponse;
    }
    @TimeLimiter(name = "accountService",fallbackMethod = "getFallBackMethod"
    )
    public CompletableFuture<UserResponse> getDetailsT(Long userId) {

        return CompletableFuture.supplyAsync(() -> {

            System.out.println("Calling Account Service...");

            UserEntity user = getUserById(userId);

            UserResponse userResponse = new UserResponse();

            userResponse.setUserId(userId);
            userResponse.setFirstName(user.getFirstName());
            userResponse.setLastName(user.getLastName());
            userResponse.setEmail(user.getEmail());

            AccountDTO accountDTO =
                    accountClient.getById(userId);

            userResponse.setAccountDTO(accountDTO);

            return userResponse;
        });
    }
    public CompletableFuture<UserResponse> getFallBackMethod(
            Long userId,
            Throwable throwable
    ) {

        System.out.println("TIME LIMITER FALLBACK CALLED");

        UserEntity user = getUserById(userId);

        UserResponse userResponse = new UserResponse();

        userResponse.setUserId(userId);
        userResponse.setFirstName(user.getFirstName());
        userResponse.setLastName(user.getLastName());
        userResponse.setEmail(user.getEmail());

        userResponse.setAccountDTO(null);

        return CompletableFuture.completedFuture(userResponse);
    }

    public UserEntity updateUser(Long userId ,UserEntity User) {
        UserEntity user = userRepository.findById(userId).orElse(null);
        user.setFirstName(User.getFirstName());
        user.setLastName(User.getLastName());
        user.setEmail(User.getEmail());
        if (User.getPassword() != null && !User.getPassword().isBlank()) {
            user.setPassword(passwordEncoder.encode(User.getPassword()));
        }
        return userRepository.save(user);
    }

    public void deleteUser(Long userId) {
         userRepository.deleteById(userId);
    }

    public void loopgetDetails() {

        String sampleUrl = "http://localhost:8080/users/details/1";

        HttpClient client = HttpClient.newHttpClient();

        List<CompletableFuture<HttpResponse<String>>> futures =
                new ArrayList<>();

        System.out.println("Sending 5 requests simultaneously...");

        for (int i = 1; i <= 5; i++) {

            int requestNumber = i;

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(sampleUrl))
                    .GET()
                    .build();

            CompletableFuture<HttpResponse<String>> future =
                    client.sendAsync(
                                    request,
                                    HttpResponse.BodyHandlers.ofString()
                            )
                            .thenApply(response -> {

                                System.out.println(
                                        "Request " + requestNumber +
                                                " completed with status: " +
                                                response.statusCode()
                                );

                                System.out.println(
                                        "Request " + requestNumber +
                                                " response: " +
                                                response.body()
                                );

                                return response;
                            })
                            .exceptionally(error -> {

                                System.out.println(
                                        "Request " + requestNumber +
                                                " failed: " +
                                                error.getMessage()
                                );

                                return null;
                            });

            futures.add(future);
        }

        // Wait until all 5 requests are completed
        CompletableFuture.allOf(
                futures.toArray(new CompletableFuture[0])
        ).join();

        System.out.println("All 5 requests completed.");
    }
}
