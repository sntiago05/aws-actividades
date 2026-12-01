package com.santiago.product_api.product;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

record StockRequest(@NotNull @PositiveOrZero Integer stock) {
}
