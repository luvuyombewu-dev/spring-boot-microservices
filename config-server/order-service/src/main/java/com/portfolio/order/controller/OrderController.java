package com.portfolio.order.controller;
import com.portfolio.order.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/api/orders")
public class OrderController {
    @Autowired
    private OrderService orderService;
    @GetMapping("/{userId}/user")
    public String getOrderWithUser(@PathVariable String userId) {
        return orderService.getUserDetails(userId);
    }
}
