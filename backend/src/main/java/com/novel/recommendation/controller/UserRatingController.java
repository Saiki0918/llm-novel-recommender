package com.novel.recommendation.controller;

import com.novel.recommendation.entity.UserRating;
import com.novel.recommendation.service.UserRatingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/ratings")
@CrossOrigin(origins = "*")
public class UserRatingController {

    @Autowired
    private UserRatingService userRatingService;

    @GetMapping
    public ResponseEntity<List<UserRating>> getAllRatings(@RequestParam(defaultValue = "0") int page, 
                                                          @RequestParam(defaultValue = "10") int size) {
        List<UserRating> ratings = userRatingService.getAllRatings(page, size);
        return new ResponseEntity<>(ratings, HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserRating> getRatingById(@PathVariable Long id) {
        UserRating rating = userRatingService.getRatingById(id);
        if (rating != null) {
            return new ResponseEntity<>(rating, HttpStatus.OK);
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    @GetMapping("/user/{userId}/novel/{novelId}")
    public ResponseEntity<UserRating> getRatingByUserIdAndNovelId(@PathVariable Long userId, @PathVariable Long novelId) {
        UserRating rating = userRatingService.getRatingByUserIdAndNovelId(userId, novelId);
        if (rating != null) {
            return new ResponseEntity<>(rating, HttpStatus.OK);
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<UserRating>> getRatingsByUserId(@PathVariable Long userId) {
        List<UserRating> ratings = userRatingService.getRatingsByUserId(userId);
        return new ResponseEntity<>(ratings, HttpStatus.OK);
    }

    @GetMapping("/novel/{novelId}")
    public ResponseEntity<List<UserRating>> getRatingsByNovelId(@PathVariable Long novelId) {
        List<UserRating> ratings = userRatingService.getRatingsByNovelId(novelId);
        return new ResponseEntity<>(ratings, HttpStatus.OK);
    }

    @PostMapping
    public ResponseEntity<UserRating> createRating(@RequestBody UserRating rating) {
        UserRating savedRating = userRatingService.saveRating(rating);
        return new ResponseEntity<>(savedRating, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<UserRating> updateRating(@PathVariable Long id, @RequestBody UserRating rating) {
        UserRating existingRating = userRatingService.getRatingById(id);
        if (existingRating != null) {
            rating.setId(id);
            UserRating updatedRating = userRatingService.saveRating(rating);
            return new ResponseEntity<>(updatedRating, HttpStatus.OK);
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRating(@PathVariable Long id) {
        UserRating existingRating = userRatingService.getRatingById(id);
        if (existingRating != null) {
            userRatingService.deleteRating(id);
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }
}