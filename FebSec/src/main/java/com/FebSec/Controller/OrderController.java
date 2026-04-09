package com.FebSec.Controller;

import com.FebSec.Model.Order;
import com.FebSec.Model.User;
import com.FebSec.Repo.UserRepo;
import com.FebSec.Service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "http://localhost:3000")
@RestController
@RequestMapping("/user/orders")
public class OrderController {
    @Autowired
    private OrderService orderService;
    @Autowired
    private UserRepo userRepo;
    @PostMapping("/place")
    public ResponseEntity<Order> placeOrder(
            @RequestParam Long userId,
            @RequestParam Long addressId
    ) {
        Order order = orderService.placeOrder(userId, addressId);
        return ResponseEntity.ok(order);
    }

    @GetMapping("/my")
    public ResponseEntity<List<Order>> getMyOrders(Authentication authentication) {
        String username = authentication.getName();

        User user = userRepo.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<Order> orders = orderService.getOrdersByUser(user);
        return ResponseEntity.ok(orders);
    }

}
