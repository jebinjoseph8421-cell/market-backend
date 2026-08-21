package com.product.controller;

import com.product.dao.CartItemRepository;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.product.dao.DAO;
import com.product.dao.UserRepository;

import com.product.entity.Cart;
import com.product.entity.Product;
import com.product.entity.User;

import com.product.dto.GoogleLoginRequest;

import com.product.service.CartService;
import com.product.service.UserService;


@RestController
@RequestMapping("/api/products")

@CrossOrigin(
origins = { "http://localhost:5173",
"https://full-market-seven.vercel.app"},
methods = {
RequestMethod.GET,
RequestMethod.POST,
RequestMethod.PUT,
RequestMethod.DELETE,
RequestMethod.OPTIONS
},
allowedHeaders = "*"
)

public class ProductController {


// =====================================================
// PRODUCT REPOSITORY
// =====================================================

@Autowired
private DAO productRepository;


@Autowired
private CartItemRepository cartItemRepository;

// =====================================================
// CART SERVICE
// =====================================================

@Autowired
private CartService cartService;


// =====================================================
// USER SERVICE
// =====================================================

@Autowired
private UserService userService;





// =====================================================
// USER REPOSITORY
// =====================================================

@Autowired
private UserRepository userRepository;



// =====================================================
// ADD PRODUCT
// =====================================================

@PostMapping("/add")
public Product addProduct(

        @RequestParam("productImg")
        MultipartFile image,

        @RequestParam("name")
        String name,

        @RequestParam("category")
        String category,

        @RequestParam("price")
        Double price,

        @RequestParam("userId")
        Long userId

) throws IOException {


    // =====================================================
    // FIND USER
    // =====================================================

    User user =
            userRepository
            .findById(userId)
            .orElseThrow(
                () ->
                new RuntimeException(
                    "User not found"
                )
            );


    // =====================================================
    // CREATE UPLOADS FOLDER
    // =====================================================

    Path uploadPath =
            Paths.get("uploads");


    if (!Files.exists(uploadPath)) {

        Files.createDirectories(
            uploadPath
        );

    }


    // =====================================================
    // GENERATE UNIQUE IMAGE FILE NAME
    // =====================================================

    String fileName =
            UUID.randomUUID()
            + "_"
            + image.getOriginalFilename();


    // =====================================================
    // CREATE FILE PATH
    // =====================================================

    Path filePath =
            uploadPath.resolve(
                fileName
            );


    // =====================================================
    // SAVE IMAGE
    // =====================================================

    Files.copy(

        image.getInputStream(),

        filePath,

        StandardCopyOption.REPLACE_EXISTING

    );


    // =====================================================
    // CREATE PRODUCT
    // =====================================================

    Product product =
            new Product();


    product.setName(
        name
    );


    product.setCategory(
        category
    );


    product.setPrice(
        price
    );


    product.setProductImg(
        fileName
    );


    // =====================================================
    // SET PRODUCT OWNER
    // =====================================================

    product.setUser(
        user
    );


    // =====================================================
    // SAVE PRODUCT
    // =====================================================

    return productRepository.save(
        product
    );

}



// =====================================================
// GET ALL PRODUCTS
// =====================================================

@GetMapping("/all")
public List<Product> getAllProducts() {

    return productRepository.findAll();

}



// =====================================================
// GET PRODUCTS BY USER
// =====================================================

@GetMapping("/user/{userId}")
public List<Product> getProductsByUser(

        @PathVariable Long userId

) {

    return productRepository
            .findByUserId(
                userId
            );

}



// =====================================================
// GET PRODUCT BY ID
// =====================================================

@GetMapping("/{id}")
public Product getProductById(

        @PathVariable Integer id

) {

    return productRepository
            .findById(id)
            .orElseThrow(
                () ->
                new RuntimeException(
                    "Product not found"
                )
            );

}



// =====================================================
// DELETE PRODUCT
// =====================================================

@DeleteMapping("/{id}")
public ResponseEntity<?> deleteProduct(@PathVariable Integer id) {

    if (!productRepository.existsById(id)) {
        return ResponseEntity.badRequest().body(
                Map.of("message", "Product not found"));
    }

    // Remove all cart items that reference this product
    cartItemRepository.deleteByProductId(id);

    // Delete the product
    productRepository.deleteById(id);

    return ResponseEntity.ok(
            Map.of("message", "Product deleted successfully"));
}


// =====================================================
// GET CART
// =====================================================

@GetMapping("/cart/{userId}")
public Cart getCart(

        @PathVariable Long userId

) {

    return cartService.getCart(
        userId
    );

}



// =====================================================
// ADD PRODUCT TO CART
// =====================================================

@PostMapping(
    "/cart/{userId}/add/{productId}"
)

public Cart addToCart(

        @PathVariable Long userId,

        @PathVariable Integer productId

) {

    return cartService.addToCart(

        userId,

        productId

    );

}



// =====================================================
// INCREASE QUANTITY
// =====================================================

@PutMapping(
    "/cart/{userId}/increase/{productId}"
)

public Cart increaseQuantity(

        @PathVariable Long userId,

        @PathVariable Integer productId

) {

    return cartService.increaseQuantity(

        userId,

        productId

    );

}



// =====================================================
// DECREASE QUANTITY
// =====================================================

@PutMapping(
    "/cart/{userId}/decrease/{productId}"
)

public Cart decreaseQuantity(

        @PathVariable Long userId,

        @PathVariable Integer productId

) {

    return cartService.decreaseQuantity(

        userId,

        productId

    );

}



// =====================================================
// REMOVE PRODUCT FROM CART
// =====================================================

@DeleteMapping(
    "/cart/{userId}/remove/{productId}"
)

public Cart removeFromCart(

        @PathVariable Long userId,

        @PathVariable Integer productId

) {

    return cartService.removeFromCart(

        userId,

        productId

    );

}



// =====================================================
// NORMAL EMAIL SIGN UP
// =====================================================

@PostMapping("/signup")

public ResponseEntity<?> signup(

        @RequestBody User user

) {

    try {

        String result =
                userService.signup(
                    user
                );

        return ResponseEntity.ok(
            Map.of(
                "message",
                result
            )
        );

    } catch (Exception e) {

        e.printStackTrace();

        return ResponseEntity
                .status(500)
                .body(
                    Map.of(
                        "message",
                        e.getMessage() == null
                                ? "Signup failed"
                                : e.getMessage()
                    )
                );

    }

}



// =====================================================
// NORMAL EMAIL + PASSWORD SIGN IN
// =====================================================

@PostMapping("/signin")

public ResponseEntity<?> signin(

        @RequestBody
        Map<String, String> loginData

) {

    try {


        // =================================================
        // GET EMAIL
        // =================================================

        String email =
                loginData.get(
                    "email"
                );


        // =================================================
        // GET PASSWORD
        // =================================================

        String password =
                loginData.get(
                    "password"
                );


        // =================================================
        // SIGN IN
        // =================================================

        User user =
                userService.signin(

                    email,

                    password

                );


        // =================================================
        // RETURN USER DATA
        // =================================================

        return ResponseEntity.ok(

            Map.of(

                "userId",
                user.getId(),

                "name",
                user.getName(),

                "email",
                user.getEmail() == null
                        ? ""
                        : user.getEmail()

            )

        );


    } catch (Exception e) {

        e.printStackTrace();

        return ResponseEntity
                .badRequest()
                .body(
                    Map.of(
                        "message",
                        e.getMessage() == null
                                ? "Invalid email or password"
                                : e.getMessage()
                    )
                );

    }

}



// =====================================================
// GOOGLE / GMAIL SIGN IN
// =====================================================

@PostMapping(
    "/google-signin"
)

public ResponseEntity<?> googleSignin(

        @RequestBody
        GoogleLoginRequest request

) {

    try {


        // =================================================
        // GET GOOGLE CREDENTIAL
        // =================================================

        String credential =
                request.getCredential();


        // =================================================
        // GOOGLE SIGN IN
        // =================================================

        User user =
                userService.googleSignin(

                    credential

                );


        // =================================================
        // RETURN USER DATA
        // =================================================

        return ResponseEntity.ok(

            Map.of(

                "userId",
                user.getId(),

                "name",
                user.getName(),

                "email",
                user.getEmail() == null
                        ? ""
                        : user.getEmail()

            )

        );


    } catch (Exception e) {

        e.printStackTrace();

        return ResponseEntity
                .badRequest()
                .body(
                    Map.of(
                        "message",
                        e.getMessage() == null
                                ? "Google authentication failed"
                                : e.getMessage()
                    )
                );

    }

}



// =====================================================
// FIREBASE PHONE OTP SIGNUP
//
// Firebase verifies OTP in React.
//
// After successful OTP verification,
// React sends:
//
// name
// email
// mobileNo
//
// Backend checks mobile number.
//
// If user exists:
//      Return existing user.
//
// If user does not exist:
//      Create new user.
// =====================================================







// =====================================================
// GET USER PROFILE BY EMAIL
// =====================================================

@GetMapping(
    "/user-profile/{email}"
)

public ResponseEntity<?> getUserByEmail(

        @PathVariable String email

) {

    try {

        User user =
                userService
                        .getUserByEmail(
                            email
                        );

        return ResponseEntity.ok(
            user
        );

    } catch (Exception e) {

        return ResponseEntity
                .status(404)
                .body(
                    Map.of(
                        "message",
                        e.getMessage() == null
                                ? "User not found"
                                : e.getMessage()
                    )
                );

    }

}


}
