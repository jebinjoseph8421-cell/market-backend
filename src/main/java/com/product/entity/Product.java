package com.product.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "products")
public class Product {


@Id
@GeneratedValue(strategy = GenerationType.IDENTITY)
private Integer id;

private String name;

private String category;

private Double price;

@Column(length = 1000)
private String productImg;

// User who added this product
@ManyToOne
@JoinColumn(name = "user_id", nullable = false)
private User user;

public Product() {
}

public Integer getId() {
    return id;
}

public void setId(Integer id) {
    this.id = id;
}

public String getName() {
    return name;
}

public void setName(String name) {
    this.name = name;
}

public String getCategory() {
    return category;
}

public void setCategory(String category) {
    this.category = category;
}

public Double getPrice() {
    return price;
}

public void setPrice(Double price) {
    this.price = price;
}

public String getProductImg() {
    return productImg;
}

public void setProductImg(String productImg) {
    this.productImg = productImg;
}

public User getUser() {
    return user;
}

public void setUser(User user) {
    this.user = user;
}


}
