package com.portfolio.order.service;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
@Service
public class OrderService {
    @Autowired
    private WebClient.Builder webClientBuilder;
    @CircuitBreaker(name = "userService", fallbackMethod = "fallbackUserDetails")
    public String getUserDetails(String userId) {
        return webClientBuilder.build()
                .get()
                .uri("http://USER-SERVICE/api/users/" + userId)
                .retrieve()
                .bodyToMono(String.class)
                .block();
    }
    public String fallbackUserDetails(String userId, Throwable t) {
        return "FALLBACK: User unavailable for ID " + userId;
    }
}
