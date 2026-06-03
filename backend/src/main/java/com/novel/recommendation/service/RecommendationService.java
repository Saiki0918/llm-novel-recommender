package com.novel.recommendation.service;

import com.novel.recommendation.entity.Novel;
import java.util.List;
import java.util.Map;

public interface RecommendationService {
    List<Novel> recommendByPopularity(int limit);
    List<Novel> recommendByUserTags(Long userId, int limit);
    List<Novel> recommendByUserRating(Long userId, int limit);
    List<Novel> recommendByHybrid(Long userId, int limit);
    
    /**
     * 语义分析推荐（只用大模型）
     * @param userId 用户ID
     * @param limit 推荐数量
     * @return 推荐的小说列表
     */
    List<Novel> recommendBySemantic(Long userId, int limit);
    
    /**
     * 语义分析推荐（带推荐理由）
     * @param userId 用户ID
     * @param limit 推荐数量
     * @return 包含小说和推荐理由的Map
     */
    Map<String, Object> recommendBySemanticWithReasons(Long userId, int limit);
    List<Novel> recommendRandom(int limit);
    
    // 获取相似用户信息
    Map<String, Object> getSimilarUsers(Long userId, int limit);
    
    // 获取相似用户详细信息列表
    List<Map<String, Object>> getSimilarUsersWithDetails(Long userId, int limit);
    
    // 获取相似用户收藏或评分的小说
    List<Map<String, Object>> getSimilarUsersNovels(Long userId, int similarUsersLimit, int novelsLimit);
    
    // 添加推荐理由相关方法
    Map<Long, String> recommendByPopularityWithReasons(int limit, Long userId);
    Map<Long, String> recommendByUserTagsWithReasons(Long userId, int limit);
    Map<Long, String> recommendByUserRatingWithReasons(Long userId, int limit);
    Map<Long, String> recommendByHybridWithReasons(Long userId, int limit);
    Map<Long, String> recommendRandomWithReasons(int limit, Long userId);
    
    /**
     * 后台预加载语义分析推荐
     * @param userId 用户ID
     * @param limit 推荐数量
     */
    void preloadSemanticRecommendation(Long userId, int limit);
    
    /**
     * 清除用户的语义分析缓存
     * @param userId 用户ID
     */
    void clearSemanticCache(Long userId);
}