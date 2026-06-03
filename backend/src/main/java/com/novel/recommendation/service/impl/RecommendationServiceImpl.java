package com.novel.recommendation.service.impl;

import com.novel.recommendation.algorithm.CollaborativeFiltering;
import com.novel.recommendation.algorithm.SemanticAnalysis;
import com.novel.recommendation.entity.Novel;
import com.novel.recommendation.entity.RecommendationLog;
import com.novel.recommendation.entity.User;
import com.novel.recommendation.entity.UserPreference;
import com.novel.recommendation.entity.UserReview;
import com.novel.recommendation.repository.NovelRepository;
import com.novel.recommendation.repository.UserPreferenceRepository;
import com.novel.recommendation.repository.UserFavoriteRepository;
import com.novel.recommendation.repository.UserReviewRepository;
import com.novel.recommendation.service.RecommendationLogService;
import com.novel.recommendation.service.RecommendationReasonGenerator;
import com.novel.recommendation.service.RecommendationService;
import com.novel.recommendation.service.RatingCalculationService;
import com.novel.recommendation.service.SemanticCacheService;
import com.novel.recommendation.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class RecommendationServiceImpl implements RecommendationService {

    @Autowired
    private NovelRepository novelRepository;

    @Autowired
    private UserPreferenceRepository userPreferenceRepository;

    @Autowired
    private UserFavoriteRepository userFavoriteRepository;

    @Autowired
    private UserReviewRepository userReviewRepository;

    @Autowired
    private CollaborativeFiltering collaborativeFiltering;

    @Autowired
    private UserService userService;

    @Autowired
    private RecommendationReasonGenerator recommendationReasonGenerator;

    @Autowired
    private RecommendationLogService recommendationLogService;

    @Autowired
    private RatingCalculationService ratingCalculationService;
    
    @Autowired
    private SemanticCacheService semanticCacheService;

    @Override
    public List<Novel> recommendByPopularity(int limit) {
        List<Novel> novels = novelRepository.findTop50ByOrderByTotalRecommendDesc();
        logRecommendation(1L, RecommendationLog.RecommendationStrategy.popular, novels);
        return novels;
    }

    @Override
    public List<Novel> recommendByUserTags(Long userId, int limit) {
        UserPreference preference = userPreferenceRepository.findByUserId(userId);
        if (preference == null || preference.getPreferredTags() == null) {
            return recommendByPopularity(limit);
        }
        String tags = preference.getPreferredTags();
        String[] tagArray = tags.split(",");
        List<Novel> allNovels = new ArrayList<>();
        for (String tag : tagArray) {
            List<Novel> tagNovels = novelRepository.findNovelsByNovelTagList_Tag_NameIgnoreCaseOrderByTotalRecommendDesc(tag.trim(), org.springframework.data.domain.PageRequest.of(0, limit / tagArray.length + 1));
            allNovels.addAll(tagNovels);
        }
        Set<Novel> uniqueNovels = new LinkedHashSet<>(allNovels);
        List<Novel> result = new ArrayList<>(uniqueNovels).stream().limit(limit).collect(Collectors.toList());
        if (result.size() < limit) {
            List<Novel> popularNovels = recommendByPopularity(limit);
            for (Novel novel : popularNovels) {
                if (!result.contains(novel)) {
                    result.add(novel);
                    if (result.size() >= limit) {
                        break;
                    }
                }
            }
        }
        logRecommendation(userId, RecommendationLog.RecommendationStrategy.tag_based, result);
        return result;
    }

    @Override
    public List<Novel> recommendByUserRating(Long userId, int limit) {
        List<Long> recommendedNovelIds = collaborativeFiltering.recommendByUserBasedCF(userId, limit, 10);
        List<Novel> novels;
        if (recommendedNovelIds.isEmpty()) {
            novels = recommendByPopularity(limit);
        } else {
            novels = new ArrayList<>();
            for (Long novelId : recommendedNovelIds) {
                Novel novel = novelRepository.findByNovelId(novelId);
                if (novel != null) {
                    novels.add(novel);
                }
            }
            logRecommendation(userId, RecommendationLog.RecommendationStrategy.collaborative, novels);
        }
        return novels;
    }

    @Autowired
    private SemanticAnalysis semanticAnalysis;

    @Override
    public List<Novel> recommendByHybrid(Long userId, int limit) {
        // 猜你喜欢默认只用协同过滤（快速）
        return recommendByUserRating(userId, limit);
    }
    
    @Override
    public List<Novel> recommendBySemantic(Long userId, int limit) {
        // 优先检查缓存
        List<Novel> cached = semanticCacheService.getCachedRecommendation(userId);
        if (cached != null) {
            System.out.println("使用缓存的语义分析推荐结果");
            return cached;
        }
        
        // 只用大模型语义分析（慢但精准）
        System.out.println("语义分析推荐模式");
        
        // 第一步：获取候选小说（通过多种方式过滤）
        Set<Long> candidateNovelIds = new HashSet<>();
        Set<Novel> candidateNovels = new HashSet<>();
        
        // 1. 获取相似用户推荐的小说
        List<Long> collaborativeRecommendations = collaborativeFiltering.recommendByUserBasedCF(userId, limit * 3, 10);
        candidateNovelIds.addAll(collaborativeRecommendations);
        
        // 2. 获取用户偏好标签和作者
        Set<String> preferredTags = new HashSet<>();
        Set<String> preferredAuthors = new HashSet<>();
        
        UserPreference preference = userPreferenceRepository.findByUserId(userId);
        if (preference != null && preference.getPreferredTags() != null) {
            String[] tags = preference.getPreferredTags().split(",");
            for (String tag : tags) {
                preferredTags.add(tag.trim());
            }
        }
        
        // 获取用户喜欢的小说（评分>=4）
        List<UserReview> userReviews = userReviewRepository.findByUserId(userId);
        List<Novel> likedNovels = userReviews.stream()
                .filter(review -> review.getRating() >= 4)
                .map(review -> novelRepository.findByNovelId(review.getNovelId()))
                .filter(novel -> novel != null)
                .collect(Collectors.toList());
        
        for (Novel likedNovel : likedNovels) {
            if (likedNovel.getAuthor() != null) {
                preferredAuthors.add(likedNovel.getAuthor());
            }
            if (likedNovel.getTags() != null) {
                String[] tags = likedNovel.getTags().split(",");
                for (String tag : tags) {
                    preferredTags.add(tag.trim());
                }
            }
        }
        
        // 3. 通过标签和作者获取候选小说
        List<Novel> allNovels = novelRepository.findAll();
        for (Novel novel : allNovels) {
            // 检查是否已阅读
            boolean hasRead = userReviews.stream()
                    .anyMatch(review -> review.getNovelId().equals(novel.getNovelId()));
            if (hasRead) {
                continue;
            }
            
            // 检查标签匹配
            boolean hasMatchingTag = false;
            if (novel.getTags() != null) {
                String[] novelTags = novel.getTags().split(",");
                for (String tag : novelTags) {
                    if (preferredTags.contains(tag.trim())) {
                        hasMatchingTag = true;
                        break;
                    }
                }
            }
            
            // 检查作者匹配
            boolean hasMatchingAuthor = false;
            if (novel.getAuthor() != null && preferredAuthors.contains(novel.getAuthor())) {
                hasMatchingAuthor = true;
            }
            
            if (hasMatchingTag || hasMatchingAuthor) {
                candidateNovelIds.add(novel.getNovelId());
            }
        }
        
        // 4. 加入高评分和高收藏小说（前50本）
        List<Novel> topRatedNovels = novelRepository.findTop50ByOrderByTotalRecommendDesc();
        for (Novel novel : topRatedNovels) {
            boolean hasRead = userReviews.stream()
                    .anyMatch(review -> review.getNovelId().equals(novel.getNovelId()));
            if (!hasRead) {
                candidateNovelIds.add(novel.getNovelId());
            }
        }
        
        // 获取所有候选小说对象，并且只保留前20本（减少大模型调用）
        List<Novel> candidateNovelsList = new ArrayList<>();
        for (Long novelId : candidateNovelIds) {
            Novel novel = novelRepository.findByNovelId(novelId);
            if (novel != null && novel.getSummary() != null) {
                candidateNovelsList.add(novel);
            }
        }
        
        // 按推荐数排序，只保留前20本（修复类型转换问题）
        candidateNovelsList.sort((n1, n2) -> {
            Long v1 = n1.getTotalRecommend();
            Long v2 = n2.getTotalRecommend();
            if (v1 == null) v1 = 0L;
            if (v2 == null) v2 = 0L;
            return Long.compare(v2, v1);
        });
        if (candidateNovelsList.size() > 20) {
            candidateNovelsList = candidateNovelsList.subList(0, 20);
        }
        candidateNovels.addAll(candidateNovelsList);
        
        System.out.println("候选小说ID数: " + candidateNovelIds.size());
        System.out.println("实际用于语义分析的候选数: " + candidateNovels.size());
        
        // 第二步：只对候选小说做语义分析
        List<Long> semanticRecommendations = new ArrayList<>();
        if (!candidateNovels.isEmpty()) {
            semanticRecommendations = semanticAnalysis.recommendByContentBased(
                userId.intValue(), 
                new ArrayList<>(candidateNovels), 
                limit * 2
            );
        }
        
        // 只用语义分析结果
        List<Novel> novels;
        if (semanticRecommendations.isEmpty()) {
            novels = recommendByPopularity(limit);
        } else {
            novels = new ArrayList<>();
            for (Long novelId : semanticRecommendations) {
                Novel novel = novelRepository.findByNovelId(novelId);
                if (novel != null) {
                    novels.add(novel);
                }
            }
            logRecommendation(userId, RecommendationLog.RecommendationStrategy.content_based, novels);
        }
        
        // 缓存结果
        semanticCacheService.cacheRecommendation(userId, novels);
        return novels;
    }
    
    @Override
    public Map<String, Object> recommendBySemanticWithReasons(Long userId, int limit) {
        Map<String, Object> result = new HashMap<>();
        List<Novel> novels = new ArrayList<>();
        Map<Long, String> reasons = new LinkedHashMap<>();
        
        // 第一步：检查缓存（含推荐理由）
        Map<String, Object> cachedData = semanticCacheService.getCachedRecommendationWithReasons(userId);
        if (cachedData != null && cachedData.containsKey("novels")) {
            System.out.println("使用缓存的语义分析推荐结果，用户ID: " + userId);
            @SuppressWarnings("unchecked")
            List<Novel> cachedNovels = (List<Novel>) cachedData.get("novels");
            @SuppressWarnings("unchecked")
            Map<Long, String> cachedReasons = (Map<Long, String>) cachedData.get("reasons");
            result.put("novels", cachedNovels);
            result.put("reasons", cachedReasons != null ? cachedReasons : new HashMap<>());
            return result;
        }
        
        // 第二步：获取候选小说（通过多种方式过滤）
        Set<Long> candidateNovelIds = new HashSet<>();
        Set<Novel> candidateNovels = new HashSet<>();
        
        // 1. 获取相似用户推荐的小说
        List<Long> collaborativeRecommendations = collaborativeFiltering.recommendByUserBasedCF(userId, limit * 3, 10);
        candidateNovelIds.addAll(collaborativeRecommendations);
        
        // 2. 获取用户偏好标签和作者
        Set<String> preferredTags = new HashSet<>();
        Set<String> preferredAuthors = new HashSet<>();
        
        UserPreference preference = userPreferenceRepository.findByUserId(userId);
        if (preference != null && preference.getPreferredTags() != null) {
            String[] tags = preference.getPreferredTags().split(",");
            for (String tag : tags) {
                preferredTags.add(tag.trim());
            }
        }
        
        // 获取用户喜欢的小说（评分>=4）
        List<UserReview> userReviews = userReviewRepository.findByUserId(userId);
        List<Novel> likedNovels = userReviews.stream()
                .filter(review -> review.getRating() >= 4)
                .map(review -> novelRepository.findByNovelId(review.getNovelId()))
                .filter(novel -> novel != null)
                .collect(Collectors.toList());
        
        for (Novel likedNovel : likedNovels) {
            if (likedNovel.getAuthor() != null) {
                preferredAuthors.add(likedNovel.getAuthor());
            }
            if (likedNovel.getTags() != null) {
                String[] tags = likedNovel.getTags().split(",");
                for (String tag : tags) {
                    preferredTags.add(tag.trim());
                }
            }
        }
        
        // 3. 通过标签和作者获取候选小说
        List<Novel> allNovels = novelRepository.findAll();
        for (Novel novel : allNovels) {
            // 检查是否已阅读
            boolean hasRead = userReviews.stream()
                    .anyMatch(review -> review.getNovelId().equals(novel.getNovelId()));
            if (hasRead) {
                continue;
            }
            
            // 检查标签匹配
            boolean hasMatchingTag = false;
            if (novel.getTags() != null) {
                String[] novelTags = novel.getTags().split(",");
                for (String tag : novelTags) {
                    if (preferredTags.contains(tag.trim())) {
                        hasMatchingTag = true;
                        break;
                    }
                }
            }
            
            // 检查作者匹配
            boolean hasMatchingAuthor = false;
            if (novel.getAuthor() != null && preferredAuthors.contains(novel.getAuthor())) {
                hasMatchingAuthor = true;
            }
            
            if (hasMatchingTag || hasMatchingAuthor) {
                candidateNovelIds.add(novel.getNovelId());
            }
        }
        
        // 4. 加入高评分和高收藏小说（前50本）
        List<Novel> topRatedNovels = novelRepository.findTop50ByOrderByTotalRecommendDesc();
        for (Novel novel : topRatedNovels) {
            boolean hasRead = userReviews.stream()
                    .anyMatch(review -> review.getNovelId().equals(novel.getNovelId()));
            if (!hasRead) {
                candidateNovelIds.add(novel.getNovelId());
            }
        }
        
        // 获取所有候选小说对象，并且只保留前20本
        List<Novel> candidateNovelsList = new ArrayList<>();
        for (Long novelId : candidateNovelIds) {
            Novel novel = novelRepository.findByNovelId(novelId);
            if (novel != null && novel.getSummary() != null) {
                candidateNovelsList.add(novel);
            }
        }
        
        // 按照0.8随机 + 0.2点击量/收藏量的权重选择前50本（有间隔避免限流）
        if (candidateNovelsList.size() > 50) {
            // 计算每本小说的综合分数
            Map<Novel, Double> scoreMap = new java.util.HashMap<>();
            for (Novel novel : candidateNovelsList) {
                long totalClick = novel.getTotalClick() != null ? novel.getTotalClick() : 0L;
                long totalRecommend = novel.getTotalRecommend() != null ? novel.getTotalRecommend() : 0L;
                
                // 归一化点击量和收藏量（简化处理）
                double popularityScore = Math.min(1.0, (totalClick + totalRecommend * 2) / 100000.0);
                
                // 随机分数 0.8 + 热度分数 0.2
                double randomScore = Math.random();
                double finalScore = randomScore * 0.8 + popularityScore * 0.2;
                
                scoreMap.put(novel, finalScore);
            }
            
            // 按综合分数排序，取前50本
            candidateNovelsList.sort((n1, n2) -> {
                double s1 = scoreMap.getOrDefault(n1, 0.0);
                double s2 = scoreMap.getOrDefault(n2, 0.0);
                return Double.compare(s2, s1);
            });
            
            candidateNovelsList = candidateNovelsList.subList(0, 50);
        }
        candidateNovels.addAll(candidateNovelsList);
        
        System.out.println("候选小说ID数: " + candidateNovelIds.size());
        System.out.println("实际用于语义分析的候选数: " + candidateNovels.size());
        
        // 第二步：对候选小说做语义分析，同时获取推荐理由
        Map<Long, String> semanticRecommendationsWithReasons = new LinkedHashMap<>();
        if (!candidateNovels.isEmpty()) {
            semanticRecommendationsWithReasons = semanticAnalysis.recommendByContentBasedWithReasons(
                userId.intValue(), 
                new ArrayList<>(candidateNovels), 
                limit * 2
            );
        }
        
        // 构建结果
        if (semanticRecommendationsWithReasons.isEmpty()) {
            novels = recommendByPopularity(limit);
            for (Novel novel : novels) {
                reasons.put(novel.getNovelId(), "近期热门小说，值得一读");
            }
        } else {
            for (Map.Entry<Long, String> entry : semanticRecommendationsWithReasons.entrySet()) {
                Long novelId = entry.getKey();
                Novel novel = novelRepository.findByNovelId(novelId);
                if (novel != null) {
                    novels.add(novel);
                    reasons.put(novelId, entry.getValue());
                }
            }
            logRecommendation(userId, RecommendationLog.RecommendationStrategy.content_based, novels);
        }
        
        // 缓存结果（含推荐理由）
        semanticCacheService.cacheRecommendationWithReasons(userId, novels, reasons);
        
        result.put("novels", novels);
        result.put("reasons", reasons);
        return result;
    }
    
    /**
     * 后台预加载语义分析推荐（异步执行）
     * @param userId 用户ID
     * @param limit 推荐数量
     */
    public void preloadSemanticRecommendation(Long userId, int limit) {
        // 检查是否已有有效缓存
        if (semanticCacheService.hasValidCache(userId)) {
            System.out.println("用户 " + userId + " 已有有效缓存，跳过预加载");
            return;
        }
        
        // 异步执行预加载
        new Thread(() -> {
            try {
                System.out.println("开始后台预加载语义分析推荐，用户ID: " + userId);
                recommendBySemanticWithReasons(userId, limit);
                System.out.println("后台预加载语义分析推荐完成，用户ID: " + userId);
            } catch (Exception e) {
                System.err.println("后台预加载语义分析推荐失败: " + e.getMessage());
                e.printStackTrace();
            }
        }).start();
    }

    @Override
    public List<Novel> recommendRandom(int limit) {
        List<Novel> allNovels = novelRepository.findAll();
        Collections.shuffle(allNovels);
        List<Novel> novels = allNovels.stream().limit(limit).collect(Collectors.toList());
        logRecommendation(1L, RecommendationLog.RecommendationStrategy.random, novels);
        return novels;
    }

    @Override
    public Map<Long, String> recommendByPopularityWithReasons(int limit, Long userId) {
        List<Novel> novels = recommendByPopularity(limit);
        return generateDefaultReasonsMap(userId, novels);
    }

    @Override
    public Map<Long, String> recommendByUserTagsWithReasons(Long userId, int limit) {
        List<Novel> novels = recommendByUserTags(userId, limit);
        return generateDefaultReasonsMap(userId, novels);
    }

    @Override
    public Map<Long, String> recommendByUserRatingWithReasons(Long userId, int limit) {
        List<Novel> novels = recommendByUserRating(userId, limit);
        return generateDefaultReasonsMap(userId, novels);
    }

    @Override
    public Map<Long, String> recommendByHybridWithReasons(Long userId, int limit) {
        List<Novel> novels = recommendByHybrid(userId, limit);
        return generateReasonsMap(userId, novels);
    }

    @Override
    public Map<Long, String> recommendRandomWithReasons(int limit, Long userId) {
        List<Novel> novels = recommendRandom(limit);
        return generateDefaultReasonsMap(userId, novels);
    }

    private Map<Long, String> generateReasonsMap(Long userId, List<Novel> novels) {
        Map<Long, String> reasonsMap = new LinkedHashMap<>();
        User user = userService.getUserById(userId);

        for (Novel novel : novels) {
            String reason = recommendationReasonGenerator.generateReason(user, novel);
            reasonsMap.put(novel.getId().longValue(), reason);
        }

        return reasonsMap;
    }

    private Map<Long, String> generateDefaultReasonsMap(Long userId, List<Novel> novels) {
        Map<Long, String> reasonsMap = new LinkedHashMap<>();
        User user = userService.getUserById(userId);

        for (Novel novel : novels) {
            String reason = recommendationReasonGenerator.generateDefaultReason(user, novel);
            reasonsMap.put(novel.getId().longValue(), reason);
        }

        return reasonsMap;
    }

    private void logRecommendation(Long userId, RecommendationLog.RecommendationStrategy strategy, List<Novel> novels) {
        try {
            String requestId = UUID.randomUUID().toString();
            List<Long> novelIds = novels.stream()
                    .map(novel -> novel.getId().longValue())
                    .collect(Collectors.toList());
            String recommendedNovelIds = new com.fasterxml.jackson.databind.ObjectMapper()
                    .writeValueAsString(novelIds);
            RecommendationLog log = new RecommendationLog();
            log.setUserId(userId);
            log.setRequestId(requestId);
            log.setStrategy(strategy);
            log.setRecommendedNovelIds(recommendedNovelIds);
            log.setCreatedAt(new Date());
            recommendationLogService.saveLog(log);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    @Override
    public Map<String, Object> getSimilarUsers(Long userId, int limit) {
        Map<String, Object> result = new HashMap<>();
        List<Map<String, Object>> similarUsers = collaborativeFiltering.getSimilarUsersWithDetails(userId, limit);
        result.put("userId", userId);
        result.put("similarUsers", similarUsers);
        return result;
    }
    
    @Override
    public List<Map<String, Object>> getSimilarUsersWithDetails(Long userId, int limit) {
        return collaborativeFiltering.getSimilarUsersWithDetails(userId, limit);
    }
    
    @Override
    public List<Map<String, Object>> getSimilarUsersNovels(Long userId, int similarUsersLimit, int novelsLimit) {
        return collaborativeFiltering.getSimilarUsersNovels(userId, similarUsersLimit, novelsLimit);
    }
    
    @Override
    public void clearSemanticCache(Long userId) {
        semanticCacheService.clearCache(userId);
        System.out.println("用户 " + userId + " 的语义分析缓存已清除");
    }
}
