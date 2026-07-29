package com.product.dao;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.product.entity.Cart;

public interface CartRepository
        extends JpaRepository<Cart, Integer> {

    Optional<Cart> findByUserId(Integer userId);

}