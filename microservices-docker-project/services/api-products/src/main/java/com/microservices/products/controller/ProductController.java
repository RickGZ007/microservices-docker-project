package com.microservices.products.controller;

import com.microservices.products.model.Product;
import com.microservices.products.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @GetMapping("/")
    public ResponseEntity<Map<String, Object>> info() {
        return ResponseEntity.ok(Map.of(
                "service", "api-products",
                "version", "1.0.0",
                "endpoints", List.of(
                        "GET  /products",
                        "GET  /products/{id}",
                        "POST /products",
                        "PUT  /products/{id}",
                        "PATCH /products/{id}/stock",
                        "DELETE /products/{id}"
                )
        ));
    }

    @GetMapping("/products")
    public ResponseEntity<Map<String, Object>> getAll(
            @RequestParam(required = false) String category) {
        List<Product> products = category != null
                ? productService.findByCategory(category)
                : productService.findAll();
        return ResponseEntity.ok(Map.of(
                "service", "api-products",
                "total", products.size(),
                "products", products
        ));
    }

    @GetMapping("/products/{id}")
    public ResponseEntity<Product> getById(@PathVariable Long id) {
        return productService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/products")
    public ResponseEntity<Map<String, Object>> create(@Valid @RequestBody Product product) {
        try {
            Product saved = productService.create(product);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(Map.of("message", "Produto criado com sucesso", "product", saved));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/products/{id}")
    public ResponseEntity<Map<String, Object>> update(
            @PathVariable Long id,
            @RequestBody Map<String, Object> fields) {
        try {
            Product updated = productService.update(id, fields);
            return ResponseEntity.ok(Map.of("message", "Produto atualizado", "product", updated));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @PatchMapping("/products/{id}/stock")
    public ResponseEntity<Map<String, Object>> updateStock(
            @PathVariable Long id,
            @RequestBody Map<String, Integer> body) {
        if (!body.containsKey("quantity")) {
            return ResponseEntity.badRequest().body(Map.of("error", "Campo 'quantity' é obrigatório"));
        }
        try {
            Product updated = productService.updateStock(id, body.get("quantity"));
            return ResponseEntity.ok(Map.of(
                    "message", "Estoque atualizado",
                    "product", Map.of("id", updated.getId(), "name", updated.getName(), "stock", updated.getStock())
            ));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/products/{id}")
    public ResponseEntity<Map<String, Object>> delete(@PathVariable Long id) {
        try {
            productService.delete(id);
            return ResponseEntity.ok(Map.of("message", "Produto #" + id + " deletado com sucesso"));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", e.getMessage()));
        }
    }
}
