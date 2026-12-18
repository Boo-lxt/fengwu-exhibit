package com.fengwu.exhibit.controller;

import com.fengwu.exhibit.entity.Product;
import com.fengwu.exhibit.repository.ProductRepository;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/products")
public class ProductController {
    private final ProductRepository repository;
    public ProductController(ProductRepository repository) { this.repository = repository; }
    @GetMapping public List<Product> list() { return repository.findAll(); }
    @GetMapping("/merchant/{merchantId}") public List<Product> merchantProducts(@PathVariable Long merchantId) {
        return repository.findByMerchantId(merchantId);
    }
    @GetMapping("/{id}") public Product get(@PathVariable Long id) { return repository.findById(id).orElseThrow(); }
    @PostMapping public Product create(@RequestBody Product product) { return repository.save(product); }
    @PutMapping("/{id}") public Product update(@PathVariable Long id, @RequestBody Product product) {
        Product existing = repository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        existing.setName(product.getName()); existing.setCategory(product.getCategory());
        existing.setDescription(product.getDescription()); existing.setPrice(product.getPrice());
        existing.setStock(product.getStock()); existing.setStatus(product.getStatus());
        if (product.getImage() != null) existing.setImage(product.getImage());
        return repository.save(existing);
    }
    @DeleteMapping("/{id}") public void delete(@PathVariable Long id) { repository.deleteById(id); }
}
