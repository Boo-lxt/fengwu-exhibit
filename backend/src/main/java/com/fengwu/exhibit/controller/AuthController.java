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
        if (request.role() != null && !customer.getRole().equalsIgnoreCase(request.role())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "当前账号不属于所选入口");
        }
        return new LoginResponse(customer.getId(), customer.getUsername(), customer.getNickname(), customer.getRole());
    }

    @PostMapping("/register")
    public LoginResponse register(@RequestBody RegisterRequest request) {
        if (request.username() == null || request.username().trim().length() < 3)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "账号至少需要3个字符");
        if (request.password() == null || request.password().length() < 6)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "密码至少需要6个字符");
        if (!"USER".equalsIgnoreCase(request.role()) && !"MERCHANT".equalsIgnoreCase(request.role()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "只能注册普通用户或商家");
        String username = request.username().trim();
        if (customers.findByUsername(username).isPresent())
            throw new ResponseStatusException(HttpStatus.CONFLICT, "该账号已存在");
        Customer customer = new Customer();
        customer.setUsername(username);
        customer.setPasswordHash(PasswordHasher.hash(request.password()));
        customer.setNickname(request.nickname() == null || request.nickname().isBlank() ? username : request.nickname().trim());
        customer.setPhone(request.phone());
        customer.setRole(request.role().toUpperCase());
        customer.setStatus("ACTIVE");
        Customer saved = customers.save(customer);
        return new LoginResponse(saved.getId(), saved.getUsername(), saved.getNickname(), saved.getRole());
    }

    public record LoginRequest(String username, String password, String role) {}
    public record RegisterRequest(String username, String password, String nickname, String phone, String role) {}
    public record LoginResponse(Long id, String username, String nickname, String role) {}
}
