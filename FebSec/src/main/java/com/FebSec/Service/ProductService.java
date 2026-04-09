package com.FebSec.Service;

import com.FebSec.Controller.ResponseProducts;
import com.FebSec.Model.Category;
import com.FebSec.Model.Product;
import com.FebSec.Repo.CategoryRepo;
import com.FebSec.Repo.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@Service
public class ProductService {

    @Autowired
    private ProductRepository productRepo;

    @Autowired
    private CategoryRepo categoryRepo;

    public Product addProduct(
            String name,
            String description,
            Double price,
            Integer inventory,
            Long categoryId,
            MultipartFile image) throws IOException {

        Category category = categoryRepo.findById(categoryId)
                .orElseThrow(() -> new RuntimeException("Category not found"));

        Product product = new Product();
        product.setName(name);
        product.setDescription(description);
        product.setPrice(price);
        product.setInventory(inventory);
        product.setEnabled(true);

        product.setCategory(category);

        if (image != null && !image.isEmpty()) {
            product.setImage(image.getBytes());
        }

        return productRepo.save(product);
    }

    public Product updateProduct(
            Long id,
            String name,
            String description,
            Double price,
            Integer inventory,
            Long categoryId,
            MultipartFile image) throws IOException {

        Product product = productRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        Category category = categoryRepo.findById(categoryId)
                .orElseThrow(() -> new RuntimeException("Category not found"));

        product.setName(name);
        product.setDescription(description);
        product.setPrice(price);
        product.setInventory(inventory);
        product.setCategory(category);

        if (image != null && !image.isEmpty()) {
            product.setImage(image.getBytes());
        }

        return productRepo.save(product);
    }

    public void updatePrice(Long id, Double price) {

        Product product = productRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        product.setPrice(price);

        productRepo.save(product);
    }

    public void updateInventory(Long id, Integer inventory) {

        Product product = productRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        product.setInventory(inventory);

        productRepo.save(product);
    }

    public void disableProduct(Long id) {

        Product product = productRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        product.setEnabled(false);

        productRepo.save(product);
    }

    public void enableProduct(Long id) {

        Product product = productRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));
        product.setEnabled(true);
        productRepo.save(product);
    }

    public void deleteById(Long id) {
        Product product = productRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));
        productRepo.delete(product);
    }

    public List<Product> getAll() {
        return productRepo.findAll();
    }

    public List<ResponseProducts> getProductsByCategory(Long categoryId) {

        return productRepo.findByCategoryId(categoryId).stream()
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

    public Product getById(Long id) {
        return productRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));
    }
}