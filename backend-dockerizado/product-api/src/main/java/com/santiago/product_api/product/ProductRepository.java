package com.santiago.product_api.product;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

interface ProductRepository extends JpaRepository<Product, Long> {
    Page<Product> findByNameContainingIgnoreCase(String name, Pageable pageable);

    Page<Product> findByActive(boolean active, Pageable pageable);

    Page<Product> findByNameContainingIgnoreCaseAndActive(String name, boolean active, Pageable pageable);
}
