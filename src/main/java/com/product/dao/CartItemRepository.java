package com.product.dao;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.product.entity.CartItem;

public interface CartItemRepository
        extends JpaRepository<CartItem, Integer> {


    Optional<CartItem> findByCartCartIdAndProductId(
            Integer cartId,
            Integer productId
    );

}