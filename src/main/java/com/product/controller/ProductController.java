package com.product.controller;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.product.dao.DAO;
import com.product.entity.Cart;
import com.product.entity.Product;
import com.product.service.CartService;

@RestController
@RequestMapping("/api/products")
@CrossOrigin(origins = "http://localhost:5173")
public class ProductController {

    @Autowired
    private DAO productRepository;

    @Autowired
    private CartService cartService;


    // =====================================================
    // ADD PRODUCT
    // =====================================================

    @PostMapping("/add")
    public Product addProduct(
            @RequestParam("productImg") MultipartFile image,
            @RequestParam("name") String name,
            @RequestParam("category") String category,
            @RequestParam("price") Double price) throws IOException {

        // Create uploads folder
        Path uploadPath = Paths.get("uploads");

        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        // Generate unique image name
        String fileName =
                UUID.randomUUID()
                + "_"
                + image.getOriginalFilename();

        // Save image
        Path filePath =
                uploadPath.resolve(fileName);

        Files.copy(
                image.getInputStream(),
                filePath,
                StandardCopyOption.REPLACE_EXISTING
        );

        // Create Product object
        Product product = new Product();

        product.setName(name);
        product.setCategory(category);
        product.setPrice(price);
        product.setProductImg(fileName);

        // Save product to MySQL
        return productRepository.save(product);
    }


    // =====================================================
    // GET ALL PRODUCTS
    // =====================================================

    @GetMapping("/all")
    public List<Product> getAllProducts() {

        return productRepository.findAll();
    }


    // =====================================================
    // GET PRODUCT BY ID
    // =====================================================

    @GetMapping("/{id}")
    public Product getProductById(
            @PathVariable Integer id) {

        return productRepository
                .findById(id)
                .orElseThrow(
                    () -> new RuntimeException(
                        "Product not found"
                    )
                );
    }


    // =====================================================
    // DELETE PRODUCT
    // =====================================================

    @DeleteMapping("/{id}")
    public String deleteProduct(
            @PathVariable Integer id) {

        productRepository.deleteById(id);

        return "Product deleted successfully";
    }


    // =====================================================
    // GET CART
    // =====================================================

    // GET:
    // http://localhost:8080/api/products/cart/1

    @GetMapping("/cart/{userId}")
    public Cart getCart(
            @PathVariable Integer userId) {

        return cartService.getCart(userId);
    }


    // =====================================================
    // ADD PRODUCT TO CART
    // =====================================================

    // POST:
    // http://localhost:8080/api/products/cart/1/add/5

    @PostMapping("/cart/{userId}/add/{productId}")
    public Cart addToCart(
            @PathVariable Integer userId,
            @PathVariable Integer productId) {

        return cartService.addToCart(
                userId,
                productId
        );
    }


    // =====================================================
    // INCREASE QUANTITY
    // =====================================================

    // PUT:
    // http://localhost:8080/api/products/cart/1/increase/5

    @PutMapping("/cart/{userId}/increase/{productId}")
    public Cart increaseQuantity(
            @PathVariable Integer userId,
            @PathVariable Integer productId) {

        return cartService.increaseQuantity(
                userId,
                productId
        );
    }


    // =====================================================
    // DECREASE QUANTITY
    // =====================================================

    // PUT:
    // http://localhost:8080/api/products/cart/1/decrease/5

    @PutMapping("/cart/{userId}/decrease/{productId}")
    public Cart decreaseQuantity(
            @PathVariable Integer userId,
            @PathVariable Integer productId) {

        return cartService.decreaseQuantity(
                userId,
                productId
        );
    }


    // =====================================================
    // REMOVE PRODUCT FROM CART
    // =====================================================

    // DELETE:
    // http://localhost:8080/api/products/cart/1/remove/5

    @DeleteMapping("/cart/{userId}/remove/{productId}")
    public Cart removeFromCart(
            @PathVariable Integer userId,
            @PathVariable Integer productId) {

        return cartService.removeFromCart(
                userId,
                productId
        );
    }

}