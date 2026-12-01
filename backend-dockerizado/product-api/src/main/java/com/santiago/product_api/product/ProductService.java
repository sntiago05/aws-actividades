package com.santiago.product_api.product;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional(readOnly = true)
class ProductService {
    private final ProductRepository products;

    ProductService(ProductRepository products) {
        this.products = products;
    }

    Page<ProductResponse> list(String name, Boolean active, Pageable pageable) {
        Page<Product> result;
        if (name == null || name.isBlank()) {
            result = active == null ? products.findAll(pageable) : products.findByActive(active, pageable);
        } else {
            result = active == null ? products.findByNameContainingIgnoreCase(name.strip(), pageable)
                    : products.findByNameContainingIgnoreCaseAndActive(name.strip(), active, pageable);
        }
        return result.map(Product::toResponse);
    }

    ProductResponse get(long id) {
        return findProduct(id).toResponse();
    }

    @Transactional
    ProductResponse create(ProductRequest request) {
        return products.save(new Product(request)).toResponse();
    }

    @Transactional
    ProductResponse replace(long id, ProductRequest request) {
        Product product = findProduct(id);
        product.replace(request);
        return product.toResponse();
    }

    @Transactional
    ProductResponse updateStock(long id, int stock) {
        Product product = findProduct(id);
        product.setStock(stock);
        return product.toResponse();
    }

    @Transactional
    void delete(long id) {
        products.delete(findProduct(id));
    }

    private Product findProduct(long id) {
        return products.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Producto no encontrado."));
    }
}
