package com.novel.recommendation.controller;

import com.novel.recommendation.entity.UserReview;
import com.novel.recommendation.service.UserReviewService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/reviews")
@CrossOrigin(origins = "*")
public class UserReviewController {

    private final UserReviewService userReviewService;
    
    @Autowired
    public UserReviewController(UserReviewService userReviewService) {
        this.userReviewService = userReviewService;
    }

    @GetMapping
    public ResponseEntity<List<UserReview>> getAllReviews(@RequestParam(defaultValue = "0") int page, 
                                                         @RequestParam(defaultValue = "10") int size) {
        List<UserReview> reviews = userReviewService.getAllReviews(page, size);
        return new ResponseEntity<>(reviews, HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserReview> getReviewById(@PathVariable Integer id) {
        UserReview review = userReviewService.getReviewById(id);
        if (review != null) {
            return new ResponseEntity<>(review, HttpStatus.OK);
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<UserReview>> getReviewsByUserId(@PathVariable Long userId) {
        List<UserReview> reviews = userReviewService.getReviewsByUserId(userId);
        return new ResponseEntity<>(reviews, HttpStatus.OK);
    }

    @GetMapping("/novel/{novelId}")
    public ResponseEntity<List<UserReview>> getReviewsByNovelId(@PathVariable Long novelId) {
        List<UserReview> reviews = userReviewService.getReviewsByNovelId(novelId);
        return new ResponseEntity<>(reviews, HttpStatus.OK);
    }

    @GetMapping("/novel/{novelId}/latest")
    public ResponseEntity<List<UserReview>> getLatestReviewsByNovelId(@PathVariable Long novelId) {
        List<UserReview> reviews = userReviewService.getRecentReviewsByNovelId(novelId);
        return new ResponseEntity<>(reviews, HttpStatus.OK);
    }

    @PostMapping
    public ResponseEntity<UserReview> createReview(@Valid @RequestBody UserReview review) {
        UserReview savedReview = userReviewService.saveReview(review);
        return new ResponseEntity<>(savedReview, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<UserReview> updateReview(@PathVariable Integer id, @Valid @RequestBody UserReview review) {
        UserReview existingReview = userReviewService.getReviewById(id);
        if (existingReview != null) {
            review.setId(id);
            UserReview updatedReview = userReviewService.saveReview(review);
            return new ResponseEntity<>(updatedReview, HttpStatus.OK);
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteReview(@PathVariable Integer id) {
        UserReview existingReview = userReviewService.getReviewById(id);
        if (existingReview != null) {
            userReviewService.deleteReview(id);
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }
}