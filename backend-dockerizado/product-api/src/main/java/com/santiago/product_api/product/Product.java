package com.santiago.product_api.product;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Entity
@Table(name = "products")
class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 64)
    private String sku;

    @Column(nullable = false, length = 160)
    private String name;

    @Column(length = 2000)
    private String description;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal price;

    @Column(nullable = false)
    private int stock;

    @Column(nullable = false)
    private boolean active;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;

    protected Product() {
    }

    Product(ProductRequest request) {
        replace(request);
        createdAt = updatedAt;
    }

    void replace(ProductRequest request) {
        sku = request.sku().strip();
        name = request.name().strip();
        description = request.description();
        price = request.price();
        stock = request.stock();
        active = request.active();
        touch();
    }

    void setStock(int stock) {
        this.stock = stock;
        touch();
    }

    private void touch() {
        updatedAt = Instant.now().truncatedTo(ChronoUnit.MICROS);
    }

    ProductResponse toResponse() {
        return new ProductResponse(id, sku, name, description, price, stock, active, createdAt, updatedAt);
    }
}
