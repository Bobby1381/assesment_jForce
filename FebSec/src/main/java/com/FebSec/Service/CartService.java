package com.FebSec.Service;

import com.FebSec.Model.Cart;
import com.FebSec.Model.CartItem;
import com.FebSec.Model.Product;
import com.FebSec.Model.User;
import com.FebSec.Repo.CartItemRepo;
import com.FebSec.Repo.CartRepository;
import com.FebSec.Repo.ProductRepository;
import com.FebSec.Repo.UserRepo;
import com.FebSec.dto.CartItemResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;


import java.util.List;

@Service
public class CartService {
    @Autowired
    private CartItemRepo cartItemRepo;

    @Autowired
    private CartRepository cartRepository;
    @Autowired
    private ProductRepository productRepository;
    @Autowired
    private AuthService authService;
    @Autowired
    private UserRepo userRepo;
    public String addToCart(Long productId, int quantity, Authentication authentication) {
        String username = authentication.getName();
        User user = userRepo.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        Cart cart = user.getCart();
        if (cart == null) {
            cart = new Cart();
            cart.setUser(user);
            cartRepository.save(cart);
        }

        CartItem cartItem = cart.getItems().stream()
                .filter(item -> item.getProduct().getId().equals(productId))
                .findFirst()
                .orElse(null);

        if (cartItem != null) {
            cartItem.setQuantity(cartItem.getQuantity() + quantity);
        } else {
            cartItem = new CartItem();
            cartItem.setCart(cart);
            cartItem.setProduct(product);
            cartItem.setQuantity(quantity);
            cart.getItems().add(cartItem);
        }

        cartItemRepo.save(cartItem);
        cartRepository.save(cart);

        return "Product added to cart";
    }


    public List<CartItemResponse> viewCart(Authentication authentication) {

        String username = authentication.getName();

        User user = userRepo.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Cart cart = user.getCart();
        if (cart == null) return List.of();

        return cart.getItems().stream().map(item -> {

            Product pro = item.getProduct();

            CartItemResponse res = new CartItemResponse();
            res.setProductId(pro.getId());
            res.setProductName(pro.getName());
            res.setPrice(pro.getPrice());
            res.setQuantity(item.getQuantity());

            res.setImageUrl("http://localhost:8080/user/" + pro.getId() + "/image");

            return res;

        }).toList();
    }

    public String removeFromCart(Long productId, Authentication authentication) {
        String username = authentication.getName();
        User user = userRepo.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Cart cart = user.getCart();
        if (cart == null || cart.getItems().isEmpty())
            throw new RuntimeException("Cart is empty");

        CartItem cartItem = cart.getItems().stream()
                .filter(item -> item.getProduct().getId().equals(productId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Product not in cart"));

        cart.getItems().remove(cartItem);
        cartItemRepo.delete(cartItem);
        cartRepository.save(cart);

        return "Product removed from cart";
    }

    public String updateCartItem(Authentication authentication, Long productId, int quantity) {
        String username = authentication.getName();
        User user = userRepo.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Cart cart = user.getCart();
        if (cart == null || cart.getItems().isEmpty()) {
            throw new RuntimeException("Cart is empty");
        }

        CartItem cartItem = cart.getItems().stream()
                .filter(item -> item.getProduct().getId().equals(productId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Product not in cart"));

        cartItem.setQuantity(quantity); // Update quantity
        cartItemRepo.save(cartItem);
        return "Cart updated successfully";
    }
}