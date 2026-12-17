package com.fengwu.exhibit.controller;

import com.fengwu.exhibit.entity.CartItem;
import com.fengwu.exhibit.repository.CartItemRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/cart")
public class CartController {
    private final CartItemRepository repository;
    public CartController(CartItemRepository repository) { this.repository = repository; }
    @GetMapping public List<CartItem> list(@RequestParam Long userId) { return repository.findByUserId(userId); }
    @PostMapping public CartItem add(@RequestParam Long userId, @RequestBody CartItem item) {
        item.setUserId(userId);
        return repository.findByUserIdAndProductId(userId, item.getProductId()).map(existing -> {
            existing.setQuantity(existing.getQuantity() + Math.max(1, item.getQuantity()));
            return repository.save(existing);
        }).orElseGet(() -> repository.save(item));
    }
    @PutMapping("/{id}") public CartItem update(@PathVariable Long id, @RequestBody CartItem item) {
        CartItem existing = repository.findById(id).orElseThrow();
        existing.setQuantity(Math.max(1, item.getQuantity()));
        return repository.save(existing);
    }
    @DeleteMapping("/{id}") public void delete(@PathVariable Long id) { repository.deleteById(id); }
    @Transactional @DeleteMapping("/user/{userId}") public void clear(@PathVariable Long userId) { repository.deleteByUserId(userId); }
}
