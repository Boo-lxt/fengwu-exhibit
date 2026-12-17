package com.fengwu.exhibit.controller;

import com.fengwu.exhibit.entity.ShippingAddress;
import com.fengwu.exhibit.repository.ShippingAddressRepository;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/addresses")
public class AddressController {
    private final ShippingAddressRepository repository;
    public AddressController(ShippingAddressRepository repository) { this.repository = repository; }
    @GetMapping public List<ShippingAddress> list(@RequestParam Long userId) { return repository.findByUserId(userId); }
    @PostMapping public ShippingAddress create(@RequestParam Long userId, @RequestBody ShippingAddress address) {
        address.setUserId(userId);
        if (Boolean.TRUE.equals(address.getIsDefault())) repository.findByUserId(userId).forEach(item -> {
            item.setIsDefault(false); repository.save(item);
        });
        return repository.save(address);
    }
    @PutMapping("/{id}") public ShippingAddress update(@PathVariable Long id, @RequestBody ShippingAddress address) {
        address.setId(id); return repository.save(address);
    }
    @DeleteMapping("/{id}") public void delete(@PathVariable Long id) { repository.deleteById(id); }
}
