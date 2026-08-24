package com.portfolio.user.controller;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/api/users")
public class UserController {
    @GetMapping("/{id}")
    public String getUser(@PathVariable String id) {
        return "User details for ID: " + id + " (from User Service)";
    }
    @GetMapping("/health")
    public String health() {
        return "User Service is UP!";
    }
}
