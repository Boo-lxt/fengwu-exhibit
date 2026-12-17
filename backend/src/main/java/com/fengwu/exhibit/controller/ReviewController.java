package com.fengwu.exhibit.controller;

import com.fengwu.exhibit.entity.Review;
import com.fengwu.exhibit.repository.ReviewRepository;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/reviews")
public class ReviewController {
    private final ReviewRepository repository;
    public ReviewController(ReviewRepository repository) { this.repository = repository; }
    @GetMapping public List<Review> list() { return repository.findAll(); }
    @PostMapping public Review create(@RequestBody Review review) { return repository.save(review); }
    @PutMapping("/{id}") public Review update(@PathVariable Long id, @RequestBody Review review) {
        Review existing = repository.findById(id).orElseThrow();
        existing.setRating(review.getRating()); existing.setContent(review.getContent());
        return repository.save(existing);
    }
    @DeleteMapping("/{id}") public void delete(@PathVariable Long id) { repository.deleteById(id); }
}
