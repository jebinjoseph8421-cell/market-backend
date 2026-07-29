package com.product.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "cart_items")
public class CartItem {


@Id
@GeneratedValue(strategy = GenerationType.IDENTITY)
private Integer cartItemId;

// =====================================
// CART
// =====================================

@JsonIgnore
@ManyToOne(fetch = FetchType.LAZY)
@JoinColumn(name = "cart_id", nullable = false)
private Cart cart;

// =====================================
// PRODUCT
// =====================================

@ManyToOne(fetch = FetchType.EAGER)
@JoinColumn(name = "product_id", nullable = false)
private Product product;

// =====================================
// QUANTITY
// =====================================

private Integer quantity;

// =====================================
// DEFAULT CONSTRUCTOR
// =====================================

public CartItem() {
}

// =====================================
// PARAMETERIZED CONSTRUCTOR
// =====================================

public CartItem(
        Cart cart,
        Product product,
        Integer quantity
) {
    this.cart = cart;
    this.product = product;
    this.quantity = quantity;
}

// =====================================
// GET CART ITEM ID
// =====================================

public Integer getCartItemId() {
    return cartItemId;
}

public void setCartItemId(Integer cartItemId) {
    this.cartItemId = cartItemId;
}

// =====================================
// GET CART
// =====================================

public Cart getCart() {
    return cart;
}

public void setCart(Cart cart) {
    this.cart = cart;
}

// =====================================
// GET PRODUCT
// =====================================

public Product getProduct() {
    return product;
}

public void setProduct(Product product) {
    this.product = product;
}

// =====================================
// GET QUANTITY
// =====================================

public Integer getQuantity() {
    return quantity;
}

public void setQuantity(Integer quantity) {
    this.quantity = quantity;
}


}
