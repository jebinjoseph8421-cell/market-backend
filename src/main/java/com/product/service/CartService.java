package com.product.service;

import java.util.Optional;

import org.springframework.stereotype.Service;

import com.product.dao.CartItemRepository;
import com.product.dao.CartRepository;
import com.product.dao.DAO;
import com.product.entity.Cart;
import com.product.entity.CartItem;
import com.product.entity.Product;

@Service
public class CartService {

    private final CartRepository cartRepository;

    private final CartItemRepository cartItemRepository;

    // Your existing Product DAO
    private final DAO dao;


    public CartService(
            CartRepository cartRepository,
            CartItemRepository cartItemRepository,
            DAO dao
    ) {

        this.cartRepository = cartRepository;

        this.cartItemRepository =
                cartItemRepository;

        this.dao = dao;
    }


    // ==========================================
    // GET CART
    // ==========================================

    public Cart getCart(Integer userId) {

        Optional<Cart> existingCart =
                cartRepository.findByUserId(userId);


        if (existingCart.isPresent()) {

            return existingCart.get();

        }


        // Create a new cart
        Cart newCart =
                new Cart(userId);


        return cartRepository.save(newCart);
    }


    // ==========================================
    // ADD PRODUCT TO CART
    // ==========================================

    public Cart addToCart(
            Integer userId,
            Integer productId
    ) {

        // Get existing cart
        // or create a new cart

        Cart cart =
                getCart(userId);


        // Find product using your existing DAO

        Product product =
                dao.findById(productId)
                        .orElseThrow(
                                () ->
                                new RuntimeException(
                                    "Product not found"
                                )
                        );


        // Check whether product already exists
        // in this cart

        Optional<CartItem> existingItem =
                cartItemRepository
                        .findByCartCartIdAndProductId(
                                cart.getCartId(),
                                productId
                        );


        if (existingItem.isPresent()) {

            // Product already exists
            // Increase quantity

            CartItem item =
                    existingItem.get();


            item.setQuantity(
                    item.getQuantity() + 1
            );


            cartItemRepository.save(item);

        } else {

            // Product doesn't exist
            // Add new cart item

            CartItem newItem =
                    new CartItem(
                            cart,
                            product,
                            1
                    );


            cartItemRepository.save(newItem);
        }


        return getCart(userId);
    }


    // ==========================================
    // INCREASE QUANTITY
    // ==========================================

    public Cart increaseQuantity(
            Integer userId,
            Integer productId
    ) {

        Cart cart =
                getCart(userId);


        CartItem item =
                cartItemRepository
                        .findByCartCartIdAndProductId(
                                cart.getCartId(),
                                productId
                        )
                        .orElseThrow(
                                () ->
                                new RuntimeException(
                                    "Product not found in cart"
                                )
                        );


        item.setQuantity(
                item.getQuantity() + 1
        );


        cartItemRepository.save(item);


        return getCart(userId);
    }


    // ==========================================
    // DECREASE QUANTITY
    // ==========================================

    public Cart decreaseQuantity(
            Integer userId,
            Integer productId
    ) {

        Cart cart =
                getCart(userId);


        CartItem item =
                cartItemRepository
                        .findByCartCartIdAndProductId(
                                cart.getCartId(),
                                productId
                        )
                        .orElseThrow(
                                () ->
                                new RuntimeException(
                                    "Product not found in cart"
                                )
                        );


        if (item.getQuantity() > 1) {

            item.setQuantity(
                    item.getQuantity() - 1
            );


            cartItemRepository.save(item);

        } else {

            // If quantity is 1,
            // remove the item

            cartItemRepository.delete(item);

        }


        return getCart(userId);
    }


    // ==========================================
    // REMOVE PRODUCT FROM CART
    // ==========================================

    public Cart removeFromCart(
            Integer userId,
            Integer productId
    ) {

        Cart cart =
                getCart(userId);


        CartItem item =
                cartItemRepository
                        .findByCartCartIdAndProductId(
                                cart.getCartId(),
                                productId
                        )
                        .orElseThrow(
                                () ->
                                new RuntimeException(
                                    "Product not found in cart"
                                )
                        );


        cartItemRepository.delete(item);


        return getCart(userId);
    }

}