package com.FebSec.Controller;

import com.FebSec.Model.CartItem;
import com.FebSec.Service.CartService;
import com.FebSec.dto.CartItemResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "http://localhost:3000")
@RestController
@RequestMapping("/user/cart")
public class CartController {

    @Autowired
    private CartService cartService;

    @PostMapping("/add")
    public ResponseEntity<?> addToCart(Authentication authentication,
                                       @RequestParam Long productId,
                                       @RequestParam int quantity) {
        return ResponseEntity.ok(cartService.addToCart(productId, quantity, authentication));
    }

    @GetMapping
    public ResponseEntity<List<CartItemResponse>> viewCart(Authentication authentication) {
        return ResponseEntity.ok(cartService.viewCart(authentication));
    }

    @DeleteMapping("/remove")
    public ResponseEntity<?> removeFromCart(Authentication authentication,
                                            @RequestParam Long productId) {
        return ResponseEntity.ok(cartService.removeFromCart(productId, authentication));
    }
}