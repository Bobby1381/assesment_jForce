package com.FebSec.Controller;

import com.FebSec.Config.JwtUtil;
import com.FebSec.Model.Cart;
import com.FebSec.Model.Role;
import com.FebSec.Model.User;
import com.FebSec.Repo.UserRepo;
import com.FebSec.dto.RegisterRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
@CrossOrigin(origins = "http://localhost:3000")
@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private UserRepo repo;
    @Autowired private PasswordEncoder encoder;
    @Autowired private JwtUtil jwt;

    @PostMapping("/register-user")
    public String registerUser(@RequestBody RegisterRequest request) {
        if (repo.findByUsername(request.getUsername()).isPresent()) {
            throw new RuntimeException("Username already exists");
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(encoder.encode(request.getPassword()));
        user.setRole(Role.ROLE_ADMIN);

        Cart cart = new Cart();
        cart.setUser(user);
        user.setCart(cart);

        repo.save(user);
        return "User Registered";
    }

//    @PostMapping("/register-admin")
//    public String registerAdmin(@RequestBody User user) {
//        user.setPassword(encoder.encode(user.getPassword()));
//        user.setRole(Role.ROLE_ADMIN);
//        repo.save(user);
//        return "Admin Registered";
//    }

    @PostMapping("/login")
    public Map<String,String> login(@RequestBody User req) {

        User user = repo.findByUsername(req.getUsername())
                .orElseThrow();

        if (!encoder.matches(req.getPassword(), user.getPassword()))
            throw new RuntimeException("Invalid Credentials");

        String token = jwt.generateToken(user.getUsername());

        return Map.of(
                "token", token,
                "role", user.getRole().name()
        );
    }
}