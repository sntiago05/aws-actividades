package com.santiago.product_api.product;

import java.util.List;
import org.springframework.data.domain.Page;

record ProductPage(List<ProductResponse> items, int page, int size, long totalElements, int totalPages) {
    static ProductPage from(Page<ProductResponse> result) {
        return new ProductPage(result.getContent(), result.getNumber(),
                result.getSize(), result.getTotalElements(), result.getTotalPages());
    }
}
