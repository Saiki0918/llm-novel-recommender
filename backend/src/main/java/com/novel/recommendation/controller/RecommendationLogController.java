package com.novel.recommendation.controller;

import com.novel.recommendation.entity.RecommendationLog;
import com.novel.recommendation.service.RecommendationLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/recommendation-logs")
@CrossOrigin(origins = "*")
public class RecommendationLogController {

    @Autowired
    private RecommendationLogService recommendationLogService;

    @GetMapping
    public ResponseEntity<List<RecommendationLog>> getAllLogs(@RequestParam(defaultValue = "0") int page,
                                                             @RequestParam(defaultValue = "10") int size) {
        List<RecommendationLog> logs = recommendationLogService.getAllLogs(page, size);
        return new ResponseEntity<>(logs, HttpStatus.OK);
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<RecommendationLog>> getLogsByUserId(@PathVariable Long userId,
                                                                 @RequestParam(defaultValue = "0") int page,
                                                                 @RequestParam(defaultValue = "10") int size) {
        List<RecommendationLog> logs = recommendationLogService.getLogsByUserId(userId, page, size);
        return new ResponseEntity<>(logs, HttpStatus.OK);
    }

    @GetMapping("/strategy/{strategy}")
    public ResponseEntity<List<RecommendationLog>> getLogsByStrategy(@PathVariable RecommendationLog.RecommendationStrategy strategy,
                                                                   @RequestParam(defaultValue = "0") int page,
                                                                   @RequestParam(defaultValue = "10") int size) {
        List<RecommendationLog> logs = recommendationLogService.getLogsByStrategy(strategy, page, size);
        return new ResponseEntity<>(logs, HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<RecommendationLog> getLogById(@PathVariable Long id) {
        RecommendationLog log = recommendationLogService.getLogById(id);
        if (log != null) {
            return new ResponseEntity<>(log, HttpStatus.OK);
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    @PostMapping
    public ResponseEntity<RecommendationLog> createLog(@RequestBody RecommendationLog log) {
        RecommendationLog savedLog = recommendationLogService.saveLog(log);
        return new ResponseEntity<>(savedLog, HttpStatus.CREATED);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteLog(@PathVariable Long id) {
        recommendationLogService.deleteLog(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}