package com.santiago.product_api.product;

import java.math.BigDecimal;
import java.time.Instant;

record ProductResponse(Long id, String sku, String name, String description, BigDecimal price,
                       int stock, boolean active, Instant createdAt, Instant updatedAt) {
}
