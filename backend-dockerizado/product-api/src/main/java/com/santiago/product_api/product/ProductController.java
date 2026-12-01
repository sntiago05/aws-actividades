package com.santiago.product_api.product;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.net.URI;
import java.util.Set;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/v1/products")
class ProductController {
    private static final Set<String> SORT_FIELDS =
            Set.of("id", "sku", "name", "price", "stock", "active", "createdAt", "updatedAt");

    private final ProductService products;

    ProductController(ProductService products) {
        this.products = products;
    }

    @GetMapping
    public ProductPage list(@RequestParam(required = false) @Size(max = 160) String name,
                            @RequestParam(required = false) Boolean active,
                            @RequestParam(defaultValue = "0") @Min(0) @Max(1_000_000) int page,
                            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size,
                            @RequestParam(defaultValue = "id,asc") String sort) {
        String[] order = sort.split(",", -1);
        if (order.length != 2 || !SORT_FIELDS.contains(order[0])
                || !Set.of("asc", "desc").contains(order[1])) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Usa sort=campo,asc o sort=campo,desc con un campo permitido.");
        }
        Sort sorting = Sort.by(Sort.Direction.fromString(order[1]), order[0]);
        if (!"id".equals(order[0])) {
            sorting = sorting.and(Sort.by("id"));
        }
        return ProductPage.from(products.list(name, active, PageRequest.of(page, size, sorting)));
    }

    @GetMapping("/{id}")
    public ProductResponse get(@PathVariable @Positive long id) {
        return products.get(id);
    }

    @PostMapping
    public ResponseEntity<ProductResponse> create(@Valid @RequestBody ProductRequest request) {
        ProductResponse product = products.create(request);
        return ResponseEntity.created(URI.create("/api/v1/products/" + product.id())).body(product);
    }

    @PutMapping("/{id}")
    public ProductResponse replace(@PathVariable @Positive long id, @Valid @RequestBody ProductRequest request) {
        return products.replace(id, request);
    }

    @PatchMapping("/{id}/stock")
    public ProductResponse updateStock(@PathVariable @Positive long id, @Valid @RequestBody StockRequest request) {
        return products.updateStock(id, request.stock());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable @Positive long id) {
        products.delete(id);
    }
}
