package com.fengwu.exhibit.controller;

import com.fengwu.exhibit.entity.CarouselBanner;
import com.fengwu.exhibit.repository.CarouselBannerRepository;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/banners")
public class BannerController {
    private final CarouselBannerRepository repository;
    public BannerController(CarouselBannerRepository repository) { this.repository = repository; }
    @GetMapping public List<CarouselBanner> list() { return repository.findAll(); }
    @PostMapping public CarouselBanner create(@RequestBody CarouselBanner banner) { return repository.save(banner); }
    @PutMapping("/{id}") public CarouselBanner update(@PathVariable Long id, @RequestBody CarouselBanner banner) { banner.setId(id); return repository.save(banner); }
    @DeleteMapping("/{id}") public void delete(@PathVariable Long id) { repository.deleteById(id); }
}
