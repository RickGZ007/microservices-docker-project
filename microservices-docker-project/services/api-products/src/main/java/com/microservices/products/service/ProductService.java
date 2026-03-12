package com.microservices.products.service;

import com.microservices.products.model.Product;
import com.microservices.products.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductService {

    private final ProductRepository productRepository;

    public List<Product> findAll() {
        return productRepository.findAll();
    }

    public List<Product> findByCategory(String category) {
        return productRepository.findByCategory(category);
    }

    public Optional<Product> findById(Long id) {
        return productRepository.findById(id);
    }

    @Transactional
    public Product create(Product product) {
        if (productRepository.existsBySku(product.getSku())) {
            throw new IllegalArgumentException("SKU já cadastrado: " + product.getSku());
        }
        log.info("Criando produto: {}", product.getSku());
        return productRepository.save(product);
    }

    @Transactional
    public Product update(Long id, Map<String, Object> fields) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Produto não encontrado: " + id));

        if (fields.containsKey("name"))        product.setName((String) fields.get("name"));
        if (fields.containsKey("description")) product.setDescription((String) fields.get("description"));
        if (fields.containsKey("price"))       product.setPrice(new BigDecimal(fields.get("price").toString()));
        if (fields.containsKey("stock"))       product.setStock(((Number) fields.get("stock")).intValue());
        if (fields.containsKey("category"))    product.setCategory((String) fields.get("category"));

        log.info("Atualizando produto id: {}", id);
        return productRepository.save(product);
    }

    @Transactional
    public Product updateStock(Long id, int quantity) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Produto não encontrado: " + id));
        int newStock = product.getStock() + quantity;
        if (newStock < 0) throw new IllegalArgumentException("Estoque insuficiente");
        product.setStock(newStock);
        log.info("Estoque do produto {} atualizado: {} → {}", id, product.getStock(), newStock);
        return productRepository.save(product);
    }

    @Transactional
    public void delete(Long id) {
        if (!productRepository.existsById(id)) {
            throw new RuntimeException("Produto não encontrado: " + id);
        }
        log.info("Deletando produto id: {}", id);
        productRepository.deleteById(id);
    }
}
