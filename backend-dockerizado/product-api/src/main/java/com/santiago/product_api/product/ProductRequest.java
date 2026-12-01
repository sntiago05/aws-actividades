package com.santiago.product_api.product;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

record ProductRequest(
        @NotBlank @Size(max = 64) String sku,
        @NotBlank @Size(max = 160) String name,
        @Size(max = 2000) String description,
        @NotNull @Positive @Digits(integer = 12, fraction = 2) BigDecimal price,
        @NotNull @PositiveOrZero Integer stock,
        @NotNull Boolean active
) {
}
