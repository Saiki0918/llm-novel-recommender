package com.novel.recommendation.algorithm;

import com.novel.recommendation.entity.UserReview;
import com.novel.recommendation.entity.UserPreference;
import com.novel.recommendation.entity.UserFavorite;
import com.novel.recommendation.entity.User;
import com.novel.recommendation.entity.Novel;
import com.novel.recommendation.repository.UserReviewRepository;
import com.novel.recommendation.repository.UserPreferenceRepository;
import com.novel.recommendation.repository.UserFavoriteRepository;
import com.novel.recommendation.repository.UserRepository;
import com.novel.recommendation.repository.NovelRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import java.util.*;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class CollaborativeFiltering {

    @Autowired
    private UserReviewRepository userReviewRepository;

    @Autowired
    private UserPreferenceRepository userPreferenceRepository;

    @Autowired
    private UserFavoriteRepository userFavoriteRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private NovelRepository novelRepository;

    /**
     * 基于用户的协同过滤推荐
     * @param userId 用户ID
     * @param limit 推荐数量
     * @param similarUsersLimit 相似用户数量
     * @return 推荐的小说ID列表
     */
    public List<Long> recommendByUserBasedCF(Long userId, int limit, int similarUsersLimit) {
        System.out.println("========== 协同过滤开始 ==========");
        System.out.println("用户ID: " + userId);
        
        // 获取所有用户评论和评分
        List<UserReview> allReviews = userReviewRepository.findAll();
        System.out.println("获取到的评论数量: " + allReviews.size());
        
        // 构建用户-评分矩阵（使用原始评分1-5）
        Map<Long, Map<Long, Double>> userItemMatrix = new HashMap<>();
        for (UserReview review : allReviews) {
            if (review.getUserId() != null && review.getNovelId() != null && review.getRating() != null) {
                userItemMatrix.computeIfAbsent(review.getUserId(), k -> new HashMap<>())
                             .put(review.getNovelId(), (double) review.getRating());
            }
        }
        System.out.println("用户-评分矩阵构建完成，用户数: " + userItemMatrix.size());
        
        // 计算用户相似度
        System.out.println("开始计算用户相似度...");
        Map<Long, Double> userSimilarities = calculateUserSimilarities(userId, userItemMatrix);
        System.out.println("用户相似度计算完成，相似用户数: " + userSimilarities.size());
        
        // 获取最相似的用户
        List<Long> similarUsers = userSimilarities.entrySet().stream()
                .sorted(Map.Entry.<Long, Double>comparingByValue().reversed())
                .limit(similarUsersLimit)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
        
        System.out.println("========================================");
        System.out.println("找到的相似用户: " + similarUsers);
        System.out.println("相似度: " + userSimilarities);
        System.out.println("========================================");
        
        // 获取相似用户评分过的小说
        Map<Long, Double> recommendedItems = new HashMap<>();
        for (Long similarUser : similarUsers) {
            Map<Long, Double> similarUserRatings = userItemMatrix.get(similarUser);
            if (similarUserRatings != null) {
                for (Map.Entry<Long, Double> entry : similarUserRatings.entrySet()) {
                    Long novelId = entry.getKey();
                    Double rating = entry.getValue();
                    
                    // 如果当前用户没有评分过该小说，则添加到推荐列表
                    if (!userItemMatrix.getOrDefault(userId, new HashMap<>()).containsKey(novelId)) {
                        double similarity = userSimilarities.get(similarUser);
                        double weightedRating = rating * similarity;
                        recommendedItems.put(novelId, recommendedItems.getOrDefault(novelId, 0.0) + weightedRating);
                    }
                }
            }
        }
        
        // 根据加权评分排序并返回前N个小说ID
        return recommendedItems.entrySet().stream()
                .sorted(Map.Entry.<Long, Double>comparingByValue().reversed())
                .limit(limit)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
    }

    /**
     * 计算用户相似度（余弦相似度）
     * @param userId 用户ID
     * @param userItemMatrix 用户-评分矩阵
     * @return 用户相似度映射
     */
    private Map<Long, Double> calculateUserSimilarities(Long userId, Map<Long, Map<Long, Double>> userItemMatrix) {
        Map<Long, Double> similarities = new HashMap<>();
        Map<Long, Double> targetUserRatings = userItemMatrix.get(userId);
        
        // 获取当前用户的偏好标签和收藏
        Set<String> targetUserTags = getUserTags(userId);
        Set<Long> targetUserFavorites = getUserFavorites(userId);
        
        System.out.println("当前用户标签: " + targetUserTags);
        System.out.println("当前用户收藏数: " + targetUserFavorites.size());
        System.out.println("当前用户有评分数据: " + (targetUserRatings != null));
        
        // 获取所有用户ID（不仅仅是有评分的用户）
        Set<Long> allUserIds = new HashSet<>();
        allUserIds.addAll(userItemMatrix.keySet());
        // 也考虑有标签或收藏但没有评分的用户
        List<User> allUsers = userRepository.findAll();
        for (User user : allUsers) {
            allUserIds.add(user.getId());
        }
        
        System.out.println("所有用户数: " + allUserIds.size());
        
        for (Long otherUserId : allUserIds) {
            if (otherUserId.equals(userId)) {
                continue;
            }
            
            Map<Long, Double> otherUserRatings = userItemMatrix.get(otherUserId);
            
            // 1. 评分相似度（权重0.4）
            double ratingSimilarity = 0.0;
            if (targetUserRatings != null && otherUserRatings != null) {
                ratingSimilarity = calculateCosineSimilarity(targetUserRatings, otherUserRatings);
            }
            
            // 2. 标签相似度（权重0.3）
            double tagSimilarity = 0.0;
            try {
                Set<String> otherUserTags = getUserTags(otherUserId);
                tagSimilarity = calculateJaccardSimilarity(targetUserTags, otherUserTags);
            } catch (Exception e) {
                log.warn("计算标签相似度失败，用户: {}", otherUserId, e);
            }
            
            // 3. 收藏相似度（权重0.3）
            double favoriteSimilarity = 0.0;
            try {
                Set<Long> otherUserFavorites = getUserFavorites(otherUserId);
                favoriteSimilarity = calculateJaccardSimilarity(targetUserFavorites, otherUserFavorites);
            } catch (Exception e) {
                log.warn("计算收藏相似度失败，用户: {}", otherUserId, e);
            }
            
            // 多特征融合
            double finalSimilarity = ratingSimilarity * 0.4 + tagSimilarity * 0.3 + favoriteSimilarity * 0.3;
            
            // 只要有任何一个维度有相似度就返回，或者即使没有也返回（排序到后面）
            similarities.put(otherUserId, finalSimilarity);
            
            System.out.println("用户 " + otherUserId + " - 评分相似: " + ratingSimilarity + 
                             ", 标签相似: " + tagSimilarity + 
                             ", 收藏相似: " + favoriteSimilarity + 
                             ", 综合: " + finalSimilarity);
        }
        
        return similarities;
    }
    
    /**
     * 获取用户的偏好标签集合
     */
    private Set<String> getUserTags(Long userId) {
        Set<String> tags = new HashSet<>();
        UserPreference preference = userPreferenceRepository.findById(userId).orElse(null);
        if (preference != null && preference.getPreferredTags() != null) {
            String[] tagArray = preference.getPreferredTags().split(",");
            for (String tag : tagArray) {
                tags.add(tag.trim());
            }
        }
        return tags;
    }
    
    /**
     * 获取用户的收藏小说ID集合
     */
    private Set<Long> getUserFavorites(Long userId) {
        Set<Long> favorites = new HashSet<>();
        List<UserFavorite> favoriteList = userFavoriteRepository.findByUserId(userId);
        for (UserFavorite favorite : favoriteList) {
            if (favorite.getNovelId() != null) {
                favorites.add(favorite.getNovelId());
            }
        }
        return favorites;
    }
    
    /**
     * 计算Jaccard相似度
     */
    private double calculateJaccardSimilarity(Set<?> set1, Set<?> set2) {
        if (set1.isEmpty() || set2.isEmpty()) {
            return 0.0;
        }
        
        // 交集
        Set<Object> intersection = new HashSet<>(set1);
        intersection.retainAll(set2);
        
        // 并集
        Set<Object> union = new HashSet<>(set1);
        union.addAll(set2);
        
        return (double) intersection.size() / union.size();
    }

    /**
     * 计算评分相似度（简化方案）
     * 评分差0分：+1.0，差1分：+0.5，差2分：0，差3分：-0.5，差4分：-1.0
     * @param ratings1 用户1的评分
     * @param ratings2 用户2的评分
     * @return 评分相似度
     */
    private double calculateCosineSimilarity(Map<Long, Double> ratings1, Map<Long, Double> ratings2) {
        // 找到共同评分的小说
        Set<Long> commonItems = new HashSet<>(ratings1.keySet());
        commonItems.retainAll(ratings2.keySet());
        
        if (commonItems.isEmpty()) {
            return 0.0;
        }
        
        System.out.println("  共同评分小说数: " + commonItems.size());
        
        double totalScore = 0.0;
        for (Long itemId : commonItems) {
            double rating1 = ratings1.get(itemId);
            double rating2 = ratings2.get(itemId);
            int diff = Math.abs((int) rating1 - (int) rating2);
            
            double score = 0.0;
            switch (diff) {
                case 0:
                    score = 1.0;  // 完全一致，+1分
                    break;
                case 1:
                    score = 0.5;  // 差1分，+0.5分
                    break;
                case 2:
                    score = 0.0;  // 差2分，不加分
                    break;
                case 3:
                    score = -0.5;  // 差3分，-0.5分
                    break;
                case 4:
                    score = -1.0;  // 差4分，-1分
                    break;
                default:
                    break;
            }
            
            totalScore += score;
            System.out.println("    小说 " + itemId + ": 用户1=" + (int)rating1 + ", 用户2=" + (int)rating2 + 
                             ", 差" + diff + "分, 得分=" + score);
        }
        
        // 计算平均得分
        double avgScore = totalScore / commonItems.size();
        System.out.println("  总得分: " + totalScore + ", 平均分: " + avgScore);
        
        // 不归一化，直接返回平均分（可以有负值）
        return avgScore;
    }
    
    /**
     * 获取相似用户详细信息
     * @param userId 当前用户ID
     * @param limit 相似用户数量限制
     * @return 包含用户信息和相似度的Map列表
     */
    public List<Map<String, Object>> getSimilarUsersWithDetails(Long userId, int limit) {
        System.out.println("========== 获取相似用户详情开始 ==========");
        System.out.println("用户ID: " + userId);
        
        // 获取所有用户评论和评分
        List<UserReview> allReviews = userReviewRepository.findAll();
        System.out.println("获取到的评论数量: " + allReviews.size());
        
        // 构建用户-评分矩阵（使用原始评分1-5）
        Map<Long, Map<Long, Double>> userItemMatrix = new HashMap<>();
        for (UserReview review : allReviews) {
            if (review.getUserId() != null && review.getNovelId() != null && review.getRating() != null) {
                userItemMatrix.computeIfAbsent(review.getUserId(), k -> new HashMap<>())
                             .put(review.getNovelId(), (double) review.getRating());
            }
        }
        System.out.println("用户-评分矩阵构建完成，用户数: " + userItemMatrix.size());
        
        // 计算用户相似度
        System.out.println("开始计算用户相似度...");
        Map<Long, Double> userSimilarities = calculateUserSimilarities(userId, userItemMatrix);
        System.out.println("用户相似度计算完成，相似用户数: " + userSimilarities.size());
        
        // 获取最相似的用户并构建详细信息
        List<Map<String, Object>> similarUsersWithDetails = userSimilarities.entrySet().stream()
                .sorted(Map.Entry.<Long, Double>comparingByValue().reversed())
                .limit(limit)
                .map(entry -> {
                    Long similarUserId = entry.getKey();
                    Double similarity = entry.getValue();
                    
                    Map<String, Object> userInfo = new HashMap<>();
                    User user = userRepository.findById(similarUserId).orElse(null);
                    
                    if (user != null) {
                        userInfo.put("userId", user.getId());
                        userInfo.put("nickname", user.getNickname());
                        userInfo.put("avatarUrl", user.getAvatarUrl());
                        userInfo.put("similarity", similarity);
                        
                        // 获取用户的标签和收藏信息
                        Set<String> tags = getUserTags(similarUserId);
                        Set<Long> favorites = getUserFavorites(similarUserId);
                        userInfo.put("tags", tags);
                        userInfo.put("favoriteCount", favorites.size());
                    }
                    
                    return userInfo;
                })
                .filter(userInfo -> userInfo.containsKey("userId"))
                .collect(Collectors.toList());
        
        System.out.println("========================================");
        System.out.println("找到的相似用户详情: " + similarUsersWithDetails);
        System.out.println("========================================");
        
        return similarUsersWithDetails;
    }
    
    /**
     * 获取相似用户收藏或评分的小说
     * @param userId 当前用户ID
     * @param similarUsersLimit 相似用户数量限制
     * @param novelsLimit 小说数量限制
     * @return 包含小说和来源用户信息的列表
     */
    public List<Map<String, Object>> getSimilarUsersNovels(Long userId, int similarUsersLimit, int novelsLimit) {
        System.out.println("========== 获取相似用户小说开始 ==========");
        System.out.println("用户ID: " + userId);
        
        // 获取所有用户评论和评分
        List<UserReview> allReviews = userReviewRepository.findAll();
        
        // 构建用户-评分矩阵（使用原始评分1-5）
        Map<Long, Map<Long, Double>> userItemMatrix = new HashMap<>();
        for (UserReview review : allReviews) {
            if (review.getUserId() != null && review.getNovelId() != null && review.getRating() != null) {
                userItemMatrix.computeIfAbsent(review.getUserId(), k -> new HashMap<>())
                             .put(review.getNovelId(), (double) review.getRating());
            }
        }
        
        // 计算用户相似度
        Map<Long, Double> userSimilarities = calculateUserSimilarities(userId, userItemMatrix);
        
        // 获取最相似的用户
        List<Long> similarUsers = userSimilarities.entrySet().stream()
                .sorted(Map.Entry.<Long, Double>comparingByValue().reversed())
                .limit(similarUsersLimit)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
        
        System.out.println("找到的相似用户: " + similarUsers);
        
        // 获取当前用户已有的小说（避免重复推荐）
        Set<Long> currentUserNovels = new HashSet<>();
        Map<Long, Double> currentUserRatings = userItemMatrix.getOrDefault(userId, new HashMap<>());
        currentUserNovels.addAll(currentUserRatings.keySet());
        currentUserNovels.addAll(getUserFavorites(userId));
        
        // 收集相似用户的小说
        Map<Long, Map<String, Object>> novelMap = new HashMap<>();
        
        for (Long similarUserId : similarUsers) {
            User similarUser = userRepository.findById(similarUserId).orElse(null);
            if (similarUser == null) continue;
            
            double similarity = userSimilarities.get(similarUserId);
            
            // 获取相似用户的评分小说
            Map<Long, Double> similarUserRatings = userItemMatrix.get(similarUserId);
            if (similarUserRatings != null) {
                for (Map.Entry<Long, Double> entry : similarUserRatings.entrySet()) {
                    Long novelId = entry.getKey();
                    Double rating = entry.getValue();
                    
                    if (!currentUserNovels.contains(novelId)) {
                        if (!novelMap.containsKey(novelId)) {
                            Novel novel = novelRepository.findByNovelId(novelId);
                            if (novel != null) {
                                Map<String, Object> novelInfo = new HashMap<>();
                                novelInfo.put("novel", novel);
                                novelInfo.put("sourceUsers", new ArrayList<Map<String, Object>>());
                                novelInfo.put("score", 0.0);
                                novelMap.put(novelId, novelInfo);
                            }
                        }
                        
                        Map<String, Object> novelInfo = novelMap.get(novelId);
                        if (novelInfo != null) {
                            // 添加来源用户信息
                            Map<String, Object> sourceUser = new HashMap<>();
                            sourceUser.put("userId", similarUserId);
                            sourceUser.put("nickname", similarUser.getNickname());
                            sourceUser.put("avatarUrl", similarUser.getAvatarUrl());
                            sourceUser.put("similarity", similarity);
                            sourceUser.put("rating", rating.intValue());
                            sourceUser.put("type", "rating");
                            
                            @SuppressWarnings("unchecked")
                            List<Map<String, Object>> sourceUsers = (List<Map<String, Object>>) novelInfo.get("sourceUsers");
                            sourceUsers.add(sourceUser);
                            
                            // 增加评分权重
                            double currentScore = (double) novelInfo.get("score");
                            novelInfo.put("score", currentScore + rating * similarity);
                        }
                    }
                }
            }
            
            // 获取相似用户的收藏小说
            Set<Long> similarUserFavorites = getUserFavorites(similarUserId);
            for (Long novelId : similarUserFavorites) {
                if (!currentUserNovels.contains(novelId)) {
                    if (!novelMap.containsKey(novelId)) {
                        Novel novel = novelRepository.findByNovelId(novelId);
                        if (novel != null) {
                            Map<String, Object> novelInfo = new HashMap<>();
                            novelInfo.put("novel", novel);
                            novelInfo.put("sourceUsers", new ArrayList<Map<String, Object>>());
                            novelInfo.put("score", 0.0);
                            novelMap.put(novelId, novelInfo);
                        }
                    }
                    
                    Map<String, Object> novelInfo = novelMap.get(novelId);
                    if (novelInfo != null) {
                        // 添加来源用户信息
                        Map<String, Object> sourceUser = new HashMap<>();
                        sourceUser.put("userId", similarUserId);
                        sourceUser.put("nickname", similarUser.getNickname());
                        sourceUser.put("avatarUrl", similarUser.getAvatarUrl());
                        sourceUser.put("similarity", similarity);
                        sourceUser.put("type", "favorite");
                        
                        @SuppressWarnings("unchecked")
                        List<Map<String, Object>> sourceUsers = (List<Map<String, Object>>) novelInfo.get("sourceUsers");
                        sourceUsers.add(sourceUser);
                        
                        // 增加收藏权重（按评分5分计算）
                        double currentScore = (double) novelInfo.get("score");
                        novelInfo.put("score", currentScore + 5.0 * similarity);
                    }
                }
            }
        }
        
        // 排序并返回结果
        List<Map<String, Object>> result = novelMap.values().stream()
                .sorted((a, b) -> Double.compare((double) b.get("score"), (double) a.get("score")))
                .limit(novelsLimit)
                .collect(Collectors.toList());
        
        System.out.println("找到的相似用户小说数量: " + result.size());
        System.out.println("========================================");
        
        return result;
    }
}
