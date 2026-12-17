package com.fengwu.exhibit.controller;

import com.fengwu.exhibit.entity.ReturnRequest;
import com.fengwu.exhibit.repository.ReturnRequestRepository;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/returns")
public class ReturnController {
    private final ReturnRequestRepository repository;
    public ReturnController(ReturnRequestRepository repository) { this.repository = repository; }
    @GetMapping public List<ReturnRequest> list() { return repository.findAll(); }
    @PostMapping public ReturnRequest create(@RequestBody ReturnRequest request) { return repository.save(request); }
    @PutMapping("/{id}") public ReturnRequest update(@PathVariable Long id, @RequestBody ReturnRequest request) { request.setId(id); return repository.save(request); }
    @DeleteMapping("/{id}") public void delete(@PathVariable Long id) { repository.deleteById(id); }
}
