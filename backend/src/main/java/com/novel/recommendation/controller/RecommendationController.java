package com.novel.recommendation.controller;

import com.novel.recommendation.entity.Novel;
import com.novel.recommendation.service.RecommendationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/recommendations")
@CrossOrigin(origins = "*")
public class RecommendationController {

    @Autowired
    private RecommendationService recommendationService;

    @GetMapping("/popular")
    public ResponseEntity<List<Novel>> getPopularRecommendations(@RequestParam(defaultValue = "10") int limit) {
        List<Novel> recommendations = recommendationService.recommendByPopularity(limit);
        return new ResponseEntity<>(recommendations, HttpStatus.OK);
    }

    @GetMapping("/user/{userId}/tags")
    public ResponseEntity<List<Novel>> getTagBasedRecommendations(@PathVariable Long userId, 
                                                                  @RequestParam(defaultValue = "10") int limit) {
        List<Novel> recommendations = recommendationService.recommendByUserTags(userId, limit);
        return new ResponseEntity<>(recommendations, HttpStatus.OK);
    }

    @GetMapping("/user/{userId}/rating")
    public ResponseEntity<List<Novel>> getRatingBasedRecommendations(@PathVariable Long userId, 
                                                                    @RequestParam(defaultValue = "10") int limit) {
        List<Novel> recommendations = recommendationService.recommendByUserRating(userId, limit);
        return new ResponseEntity<>(recommendations, HttpStatus.OK);
    }

    @GetMapping("/user/{userId}/hybrid")
    public ResponseEntity<List<Novel>> getHybridRecommendations(@PathVariable Long userId, 
                                                               @RequestParam(defaultValue = "10") int limit) {
        List<Novel> recommendations = recommendationService.recommendByHybrid(userId, limit);
        return new ResponseEntity<>(recommendations, HttpStatus.OK);
    }
    
    /**
     * 语义分析推荐（只用大模型）
     * @param userId 用户ID
     * @param limit 推荐数量
     * @return 推荐的小说列表
     */
    @GetMapping("/user/{userId}/semantic")
    public ResponseEntity<Map<String, Object>> getSemanticRecommendations(@PathVariable Long userId, 
                                                                     @RequestParam(defaultValue = "10") int limit) {
        Map<String, Object> recommendations = recommendationService.recommendBySemanticWithReasons(userId, limit);
        return new ResponseEntity<>(recommendations, HttpStatus.OK);
    }

    @GetMapping("/random")
    public ResponseEntity<List<Novel>> getRandomRecommendations(@RequestParam(defaultValue = "10") int limit) {
        List<Novel> recommendations = recommendationService.recommendRandom(limit);
        return new ResponseEntity<>(recommendations, HttpStatus.OK);
    }

    // 添加带有推荐理由的API接口
    @GetMapping("/popular/with-reasons")
    public ResponseEntity<Map<Long, String>> getPopularRecommendationsWithReasons(@RequestParam(defaultValue = "10") int limit,
                                                                                 @RequestParam Long userId) {
        Map<Long, String> recommendations = recommendationService.recommendByPopularityWithReasons(limit, userId);
        return new ResponseEntity<>(recommendations, HttpStatus.OK);
    }

    @GetMapping("/user/{userId}/tags/with-reasons")
    public ResponseEntity<Map<Long, String>> getTagBasedRecommendationsWithReasons(@PathVariable Long userId, 
                                                                                 @RequestParam(defaultValue = "10") int limit) {
        Map<Long, String> recommendations = recommendationService.recommendByUserTagsWithReasons(userId, limit);
        return new ResponseEntity<>(recommendations, HttpStatus.OK);
    }

    @GetMapping("/user/{userId}/rating/with-reasons")
    public ResponseEntity<Map<Long, String>> getRatingBasedRecommendationsWithReasons(@PathVariable Long userId, 
                                                                                     @RequestParam(defaultValue = "10") int limit) {
        Map<Long, String> recommendations = recommendationService.recommendByUserRatingWithReasons(userId, limit);
        return new ResponseEntity<>(recommendations, HttpStatus.OK);
    }

    @GetMapping("/user/{userId}/hybrid/with-reasons")
    public ResponseEntity<Map<Long, String>> getHybridRecommendationsWithReasons(@PathVariable Long userId, 
                                                                                @RequestParam(defaultValue = "10") int limit) {
        Map<Long, String> recommendations = recommendationService.recommendByHybridWithReasons(userId, limit);
        return new ResponseEntity<>(recommendations, HttpStatus.OK);
    }

    @GetMapping("/random/with-reasons")
    public ResponseEntity<Map<Long, String>> getRandomRecommendationsWithReasons(@RequestParam(defaultValue = "10") int limit,
                                                                                @RequestParam Long userId) {
        Map<Long, String> recommendations = recommendationService.recommendRandomWithReasons(limit, userId);
        return new ResponseEntity<>(recommendations, HttpStatus.OK);
    }
    
    // 获取相似用户详细信息
    @GetMapping("/user/{userId}/similar-users")
    public ResponseEntity<List<Map<String, Object>>> getSimilarUsers(@PathVariable Long userId,
                                                                     @RequestParam(defaultValue = "10") int limit) {
        List<Map<String, Object>> similarUsers = recommendationService.getSimilarUsersWithDetails(userId, limit);
        return new ResponseEntity<>(similarUsers, HttpStatus.OK);
    }
    
    // 获取相似用户收藏或评分的小说
    @GetMapping("/user/{userId}/similar-users-novels")
    public ResponseEntity<List<Map<String, Object>>> getSimilarUsersNovels(@PathVariable Long userId,
                                                                           @RequestParam(defaultValue = "10") int similarUsersLimit,
                                                                           @RequestParam(defaultValue = "20") int novelsLimit) {
        List<Map<String, Object>> novels = recommendationService.getSimilarUsersNovels(userId, similarUsersLimit, novelsLimit);
        return new ResponseEntity<>(novels, HttpStatus.OK);
    }
    
    /**
     * 后台预加载语义分析推荐
     * @param userId 用户ID
     * @param limit 推荐数量
     * @return 操作结果
     */
    @GetMapping("/user/{userId}/preload-semantic")
    public ResponseEntity<Map<String, String>> preloadSemanticRecommendation(@PathVariable Long userId,
                                                                              @RequestParam(defaultValue = "12") int limit) {
        recommendationService.preloadSemanticRecommendation(userId, limit);
        Map<String, String> result = new HashMap<>();
        result.put("status", "started");
        result.put("message", "语义分析推荐预加载已启动");
        return new ResponseEntity<>(result, HttpStatus.OK);
    }
    
    /**
     * 清除用户的语义分析缓存
     * @param userId 用户ID
     * @return 操作结果
     */
    @DeleteMapping("/user/{userId}/clear-semantic-cache")
    public ResponseEntity<Map<String, String>> clearSemanticCache(@PathVariable Long userId) {
        recommendationService.clearSemanticCache(userId);
        Map<String, String> result = new HashMap<>();
        result.put("status", "success");
        result.put("message", "语义分析缓存已清除");
        return new ResponseEntity<>(result, HttpStatus.OK);
    }
}