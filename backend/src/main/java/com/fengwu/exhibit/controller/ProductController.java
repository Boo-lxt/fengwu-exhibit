package com.fengwu.exhibit.controller;

import com.fengwu.exhibit.entity.Product;
import com.fengwu.exhibit.repository.ProductRepository;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {
    private final ProductRepository repository;
    public ProductController(ProductRepository repository) { this.repository = repository; }
    @GetMapping public List<Product> list() { return repository.findAll(); }
    @GetMapping("/{id}") public Product get(@PathVariable Long id) { return repository.findById(id).orElseThrow(); }
    @PostMapping public Product create(@RequestBody Product product) { return repository.save(product); }
    @PutMapping("/{id}") public Product update(@PathVariable Long id, @RequestBody Product product) { product.setId(id); return repository.save(product); }
    @DeleteMapping("/{id}") public void delete(@PathVariable Long id) { repository.deleteById(id); }
}
