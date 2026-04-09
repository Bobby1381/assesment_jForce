package com.FebSec.Controller;

import com.FebSec.Model.Product;
import com.FebSec.Service.OrderService;
import com.FebSec.Service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
@CrossOrigin(origins = "http://localhost:3000")
@RestController
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private OrderService orderService;

    @Autowired
    private ProductService productService;

    // View all orders
    @GetMapping("/orders")
    public ResponseEntity<?> allOrders() {
        return ResponseEntity.ok(orderService.getAllOrders());
    }

    // Add product with category, inventory and image
    @PostMapping("/products")
    public ResponseEntity<?> addProduct(
            @RequestParam String name,
            @RequestParam String description,
            @RequestParam Double price,
            @RequestParam Integer inventory,
            @RequestParam Long categoryId,
            @RequestParam MultipartFile image) {

        try {
            Product saved = productService.addProduct(
                    name,
                    description,
                    price,
                    inventory,
                    categoryId,
                    image
            );

            return new ResponseEntity<>(saved, HttpStatus.CREATED);

        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/products/{id}")
    public ResponseEntity<?> updateProduct(
            @PathVariable Long id,
            @RequestParam String name,
            @RequestParam String description,
            @RequestParam Double price,
            @RequestParam Integer inventory,
            @RequestParam Long categoryId,
            @RequestParam(required = false) MultipartFile image) {

        try {
            Product updated = productService.updateProduct(
                    id,
                    name,
                    description,
                    price,
                    inventory,
                    categoryId,
                    image
            );

            return ResponseEntity.ok(updated);

        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PatchMapping("/products/{id}/price")
    public ResponseEntity<?> updatePrice(
            @PathVariable Long id,
            @RequestParam Double price) {

        productService.updatePrice(id, price);
        return ResponseEntity.ok("Price updated successfully");
    }

    @PatchMapping("/products/{id}/inventory")
    public ResponseEntity<?> updateInventory(
            @PathVariable Long id,
            @RequestParam Integer inventory) {

        productService.updateInventory(id, inventory);
        return ResponseEntity.ok("Inventory updated successfully");
    }

    @PatchMapping("/products/{id}/disable")
    public ResponseEntity<?> disableProduct(@PathVariable Long id) {

        productService.disableProduct(id);
        return ResponseEntity.ok("Product disabled successfully");
    }

    @PatchMapping("/products/{id}/enable")
    public ResponseEntity<?> enableProduct(@PathVariable Long id) {

        productService.enableProduct(id);
        return ResponseEntity.ok("Product enabled successfully");
    }

    @DeleteMapping("/products/{id}")
    public ResponseEntity<?> deleteProduct(@PathVariable Long id) {

        productService.deleteById(id);
        return ResponseEntity.ok("Product deleted successfully");
    }
}