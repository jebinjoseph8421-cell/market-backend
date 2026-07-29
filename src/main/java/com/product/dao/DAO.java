package com.product.dao;



import org.springframework.data.jpa.repository.JpaRepository;

import com.product.entity.Product;

public interface DAO extends JpaRepository<Product, Integer> {

}