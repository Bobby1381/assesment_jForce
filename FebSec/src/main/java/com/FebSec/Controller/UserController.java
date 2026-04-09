package com.FebSec.Controller;

import com.FebSec.Model.Order;
import com.FebSec.Model.Product;
import com.FebSec.Model.User;
import com.FebSec.Repo.UserRepo;
import com.FebSec.Service.AddressService;
import com.FebSec.Service.CartService;
import com.FebSec.Service.OrderService;
import com.FebSec.Service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
@CrossOrigin(origins = "http://localhost:3000")
@RestController
@RequestMapping("/user")
public class UserController {

    @Autowired
    private ProductService productService;

    @Autowired
    private CartService cartService;
    @Autowired
    private UserRepo userRepo;

    @Autowired
    private AddressService addressService;

    @Autowired
    private OrderService orderService;

    // View all enabled products
    @GetMapping("/all")
    public List<ResponseProducts> getAllProducts() {

        return productService.getAll().stream()
                .filter(Product::isEnabled)
                .map(pro -> {
                    ResponseProducts res = new ResponseProducts();
                    res.setId(pro.getId());
                    res.setName(pro.getName());
                    res.setPrice(pro.getPrice());
                    res.setImageURL("http://localhost:8080/user/" + pro.getId() + "/image");
                    return res;
                }).toList();
    }

    @GetMapping("/category/{categoryId}")
    public List<ResponseProducts> getProductsByCategory(@PathVariable Long categoryId) {
        return productService.getProductsByCategory(categoryId);
    }

    @GetMapping("/{id}/image")
    public ResponseEntity<byte[]> getImage(@PathVariable Long id) {

        Product product = productService.getById(id);

        return ResponseEntity.ok()
                .contentType(MediaType.IMAGE_JPEG)
                .body(product.getImage());
    }
    @PostMapping("/add")
    public ResponseEntity<?> addToCart(Authentication authentication,
                                       @RequestParam Long productId,
                                       @RequestParam int quantity) {
        return ResponseEntity.ok(cartService.addToCart(productId, quantity, authentication));
    }

    @PutMapping("/cart/update")
    public ResponseEntity<?> updateCart(
            Authentication authentication,
            @RequestParam Long productId,
            @RequestParam int quantity) {

        cartService.updateCartItem(authentication, productId, quantity);
        return ResponseEntity.ok("Cart updated successfully");
    }

    @DeleteMapping("/cart/remove/{productId}")
    public ResponseEntity<?> removeFromCart(
            Authentication authentication,
            @PathVariable Long productId) {

        return ResponseEntity.ok(cartService.removeFromCart(productId, authentication));
    }

    @PostMapping("/address")
    public ResponseEntity<?> addAddress(
            @AuthenticationPrincipal org.springframework.security.core.userdetails.User loggedUser,
            @RequestParam String city,
            @RequestParam String state,
            @RequestParam String country,
            @RequestParam String pinCode,
            @RequestParam String fullAddress) {

        User user = userRepo.findByUsername(loggedUser.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

        addressService.addAddress(user.getId(), city, state, country, pinCode, fullAddress);

        return ResponseEntity.ok("Address added successfully");
    }

    @PostMapping("/checkout/{addressId}")
    public ResponseEntity<?> checkout(
            @AuthenticationPrincipal org.springframework.security.core.userdetails.User loggedUser,
            @PathVariable Long addressId) {

        User user = userRepo.findByUsername(loggedUser.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Order order = orderService.placeOrder(user.getId(), addressId);

        return ResponseEntity.ok(order);
    }
}