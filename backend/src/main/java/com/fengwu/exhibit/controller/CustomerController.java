package com.fengwu.exhibit.controller;

import com.fengwu.exhibit.entity.Customer;
import com.fengwu.exhibit.repository.CustomerRepository;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/users")
public class CustomerController {
    private final CustomerRepository repository;
    public CustomerController(CustomerRepository repository) { this.repository = repository; }
    @GetMapping public List<Customer> list() { return repository.findAll(); }
    @GetMapping("/{id}") public Customer get(@PathVariable Long id) { return repository.findById(id).orElseThrow(); }
    @PostMapping public Customer create(@RequestBody Customer user) { return repository.save(user); }
    @PutMapping("/{id}") public Customer update(@PathVariable Long id, @RequestBody Customer user) { user.setId(id); return repository.save(user); }
    @DeleteMapping("/{id}") public void delete(@PathVariable Long id) { repository.deleteById(id); }
}
