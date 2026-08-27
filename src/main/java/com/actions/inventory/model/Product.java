package com.actions.inventory.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "products")
public class Product {

     @Id
     @GeneratedValue(strategy = GenerationType.IDENTITY)
     private Long id;

     @Column(nullable = false, length = 120)
     private String name;

     @Column(length = 1000)
     private String description;

     @Column(nullable = false, precision = 12, scale = 2)
     private BigDecimal price;

     @Column(nullable = false)
     private Integer stockQuantity;

     @Column(nullable = false, updatable = false)
     private Instant createdAt;

     @Column(nullable = false)
     private Instant updatedAt;

     public Product() {
     }

     public Product(String name, String description, BigDecimal price, Integer stockQuantity) {
           this.name = name;
           this.description = description;
           this.price = price;
           this.stockQuantity = stockQuantity;
           this.createdAt = Instant.now();
           this.updatedAt = Instant.now();
     }

     public void update(String name, String description, BigDecimal price, Integer stockQuantity) {
          this.name = name;
          this.description = description;
          this.price = price;
          this.stockQuantity = stockQuantity;
          this.updatedAt = Instant.now();
     }

     public Long getId() {
      return id;
     }

     public String getName() {
      return name;
     }

     public String getDescription() {
      return description;
     }

     public BigDecimal getPrice() {
      return price;
     }

     public Integer getStockQuantity() {
      return stockQuantity;
     }

     public Instant getCreatedAt() {
      return createdAt;
     }

     public Instant getUpdatedAt() {
      return updatedAt;
     }
}