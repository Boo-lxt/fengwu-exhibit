package com.fengwu.exhibit.controller;

import com.fengwu.exhibit.entity.Customer;
import com.fengwu.exhibit.repository.CustomerRepository;
import com.fengwu.exhibit.service.PasswordHasher;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final CustomerRepository customers;

    public AuthController(CustomerRepository customers) {
        this.customers = customers;
    }

    @PostMapping("/login")
    public LoginResponse login(@RequestBody LoginRequest request) {
        Customer customer = customers.findByUsername(request.username())
                .filter(account -> "ACTIVE".equals(account.getStatus()))
                .filter(account -> PasswordHasher.matches(request.password(), account.getPasswordHash()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "账号或密码错误"));
        return new LoginResponse(customer.getId(), customer.getUsername(), customer.getNickname(), customer.getRole());
    }

    public record LoginRequest(String username, String password) {}
    public record LoginResponse(Long id, String username, String nickname, String role) {}
}
