
package com.product.dao;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.product.entity.Product;

public interface DAO extends JpaRepository<Product, Integer> {

    List<Product> findByUserId(Long userId);

}

