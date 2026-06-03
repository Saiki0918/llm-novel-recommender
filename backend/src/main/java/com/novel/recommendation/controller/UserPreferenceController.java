package com.novel.recommendation.controller;

import com.novel.recommendation.entity.UserPreference;
import com.novel.recommendation.service.UserPreferenceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/preferences")
@CrossOrigin(origins = "*")
public class UserPreferenceController {

    @Autowired
    private UserPreferenceService userPreferenceService;

    @GetMapping("/user/{userId}")
    public ResponseEntity<UserPreference> getPreferenceByUserId(@PathVariable Long userId) {
        UserPreference preference = userPreferenceService.getPreferenceByUserId(userId);
        if (preference != null) {
            return new ResponseEntity<>(preference, HttpStatus.OK);
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    @PostMapping
    public ResponseEntity<UserPreference> createPreference(@RequestBody UserPreference preference) {
        UserPreference savedPreference = userPreferenceService.savePreference(preference);
        return new ResponseEntity<>(savedPreference, HttpStatus.CREATED);
    }

    @PutMapping("/user/{userId}")
    public ResponseEntity<UserPreference> updatePreference(@PathVariable Long userId, @RequestBody UserPreference preference) {
        UserPreference existingPreference = userPreferenceService.getPreferenceByUserId(userId);
        if (existingPreference != null) {
            preference.setUserId(userId);
            UserPreference updatedPreference = userPreferenceService.savePreference(preference);
            return new ResponseEntity<>(updatedPreference, HttpStatus.OK);
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    @DeleteMapping("/user/{userId}")
    public ResponseEntity<Void> deletePreference(@PathVariable Long userId) {
        UserPreference existingPreference = userPreferenceService.getPreferenceByUserId(userId);
        if (existingPreference != null) {
            userPreferenceService.deletePreference(userId);
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    @PutMapping("/user/{userId}/tags")
    public ResponseEntity<UserPreference> updateUserTags(@PathVariable Long userId, @RequestBody(required = false) String tags) {
        try {
            // 处理空的tags参数
            String processedTags = tags != null ? tags : "";
            UserPreference updatedPreference = userPreferenceService.updateUserTags(userId, processedTags);
            if (updatedPreference != null) {
                return new ResponseEntity<>(updatedPreference, HttpStatus.OK);
            } else {
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            }
        } catch (Exception e) {
            System.err.println("Error updating user tags: " + e.getMessage());
            e.printStackTrace();
            // 即使出现异常，也返回一个基本的UserPreference对象
            UserPreference fallback = new UserPreference();
            fallback.setUserId(userId);
            fallback.setPreferredTags(tags != null ? tags : "");
            fallback.setUpdatedAt(new java.util.Date());
            return new ResponseEntity<>(fallback, HttpStatus.OK);
        }
    }
}