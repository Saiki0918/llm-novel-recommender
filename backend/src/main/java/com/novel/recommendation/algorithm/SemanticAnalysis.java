package com.novel.recommendation.algorithm;

import com.novel.recommendation.entity.Novel;
import com.novel.recommendation.entity.User;
import com.novel.recommendation.entity.UserFavorite;
import com.novel.recommendation.entity.UserReview;
import com.novel.recommendation.repository.NovelRepository;
import com.novel.recommendation.repository.UserFavoriteRepository;
import com.novel.recommendation.repository.UserReviewRepository;
import com.novel.recommendation.service.AIService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class SemanticAnalysis {

    @Autowired
    private AIService aiService;

    @Autowired
    private NovelRepository novelRepository;

    @Autowired
    private UserReviewRepository userReviewRepository;

    @Autowired
    private UserFavoriteRepository userFavoriteRepository;

    /**
     * 基于内容语义分析的推荐（使用候选小说列表）
     * @param userId 用户ID
     * @param candidateNovels 候选小说列表
     * @param limit 推荐数量
     * @return 包含小说ID和推荐理由的Map
     */
    public Map<Long, String> recommendByContentBasedWithReasons(Integer userId, List<Novel> candidateNovels, int limit) {
        Map<Long, String> resultWithReasons = new LinkedHashMap<>();
        Set<Long> likedNovelIds = new HashSet<>();
        List<Novel> likedNovels = new ArrayList<>();

        // 1. 获取用户评分4分以上的小说
        List<UserReview> userReviews = userReviewRepository.findByUserId(userId.longValue());
        for (UserReview review : userReviews) {
            if (review.getRating() >= 4) {
                likedNovelIds.add(review.getNovelId());
            }
        }

        // 2. 获取用户收藏的小说
        List<UserFavorite> userFavorites = userFavoriteRepository.findByUserId(userId.longValue());
        for (UserFavorite favorite : userFavorites) {
            likedNovelIds.add(favorite.getNovelId());
        }

        if (likedNovelIds.isEmpty()) {
            return resultWithReasons;
        }

        // 3. 获取所有喜欢的小说的详细信息
        for (Long novelId : likedNovelIds) {
            Novel novel = novelRepository.findByNovelId(novelId);
            if (novel != null && novel.getSummary() != null) {
                likedNovels.add(novel);
            }
        }

        if (likedNovels.isEmpty()) {
            return resultWithReasons;
        }

        System.out.println("用户评分4分以上的小说数: " + 
            userReviews.stream().filter(r -> r.getRating() >= 4).count());
        System.out.println("用户收藏的小说数: " + userFavorites.size());
        System.out.println("用户喜欢的总小说数: " + likedNovels.size());
        System.out.println("候选小说数: " + candidateNovels.size());
        
        // 合并用户喜欢的小说成一段描述（完整内容，包括intro_text）
        StringBuilder userPreferenceBuilder = new StringBuilder();
        
        for (int i = 0; i < likedNovels.size(); i++) {
            Novel likedNovel = likedNovels.get(i);
            if (i > 0) {
                userPreferenceBuilder.append("\n---\n");
            }
            userPreferenceBuilder.append("标题: ").append(likedNovel.getTitle()).append("\n");
            if (likedNovel.getAuthor() != null) {
                userPreferenceBuilder.append("作者: ").append(likedNovel.getAuthor()).append("\n");
            }
            if (likedNovel.getTags() != null) {
                userPreferenceBuilder.append("标签: ").append(likedNovel.getTags()).append("\n");
            }
            if (likedNovel.getSummary() != null) {
                userPreferenceBuilder.append("简介: ").append(likedNovel.getSummary()).append("\n");
            }
            if (likedNovel.getIntroText() != null) {
                userPreferenceBuilder.append("详细介绍: ").append(likedNovel.getIntroText()).append("\n");
            }
        }
        
        String userPreference = userPreferenceBuilder.toString();
        System.out.println("用户偏好描述长度: " + userPreference.length());
        
        // 计算当前用户偏好与候选小说的语义相似性（只用1次API调用每本候选）
        Map<Long, Double> similarityScores = new HashMap<>();
        Map<Long, String> explanationMap = new HashMap<>();
        
        for (Novel targetNovel : candidateNovels) {
            // 构建候选小说内容（不包括intro_text，但保留其他信息）
            StringBuilder candidateContentBuilder = new StringBuilder();
            candidateContentBuilder.append("标题: ").append(targetNovel.getTitle()).append("\n");
            if (targetNovel.getAuthor() != null) {
                candidateContentBuilder.append("作者: ").append(targetNovel.getAuthor()).append("\n");
            }
            if (targetNovel.getTags() != null) {
                candidateContentBuilder.append("标签: ").append(targetNovel.getTags()).append("\n");
            }
            if (targetNovel.getSummary() != null) {
                candidateContentBuilder.append("简介: ").append(targetNovel.getSummary()).append("\n");
            }
            if (targetNovel.getStatus() != null) {
                candidateContentBuilder.append("状态: ").append(targetNovel.getStatus()).append("\n");
            }
            
            String candidateContent = candidateContentBuilder.toString();
            
            Map<String, Object> result = aiService.compareUserPreferenceWithNovel(userPreference, candidateContent);
            double similarity = (double) result.get("score");
            String explanation = (String) result.get("explanation");
            
            similarityScores.put(targetNovel.getNovelId(), similarity);
            explanationMap.put(targetNovel.getNovelId(), explanation);
            
            // 添加请求间隔，避免触发限流（1000ms）
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }

        System.out.println("语义分析完成，处理了 " + candidateNovels.size() + " 本小说");
        
        // 根据相似性分数排序，返回前N个小说ID和理由
        List<Long> sortedNovelIds = similarityScores.entrySet().stream()
                .sorted(Map.Entry.<Long, Double>comparingByValue().reversed())
                .limit(limit)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
        
        for (Long novelId : sortedNovelIds) {
            resultWithReasons.put(novelId, explanationMap.getOrDefault(novelId, "风格主题相似，值得一读"));
        }
        
        return resultWithReasons;
    }
    
    /**
     * 基于内容语义分析的推荐（使用候选小说列表）
     * @param userId 用户ID
     * @param candidateNovels 候选小说列表
     * @param limit 推荐数量
     * @return 推荐的小说ID列表
     */
    public List<Long> recommendByContentBased(Integer userId, List<Novel> candidateNovels, int limit) {
        Map<Long, String> resultWithReasons = recommendByContentBasedWithReasons(userId, candidateNovels, limit);
        return new ArrayList<>(resultWithReasons.keySet());
    }

    /**
     * 基于内容语义分析的推荐（旧接口，保持兼容）
     * @param userId 用户ID
     * @param limit 推荐数量
     * @return 推荐的小说ID列表
     */
    public List<Long> recommendByContentBased(Integer userId, int limit) {
        // 获取用户的阅读历史和评价
        List<UserReview> userReviews = userReviewRepository.findByUserId(userId.longValue());
        
        if (userReviews.isEmpty()) {
            return new ArrayList<>();
        }

        // 获取用户喜欢的小说内容
        List<Novel> likedNovels = userReviews.stream()
                .filter(review -> review.getRating() >= 4) // 只考虑评分4分以上的小说
                .map(review -> novelRepository.findByNovelId(review.getNovelId()))
                .filter(novel -> novel != null && novel.getSummary() != null)
                .collect(Collectors.toList());

        if (likedNovels.isEmpty()) {
            return new ArrayList<>();
        }

        // 从用户喜欢的小说中提取标签和作者
        Set<String> preferredTags = new HashSet<>();
        Set<String> preferredAuthors = new HashSet<>();
        
        for (Novel likedNovel : likedNovels) {
            if (likedNovel.getTags() != null) {
                String[] tags = likedNovel.getTags().split(",");
                for (String tag : tags) {
                    preferredTags.add(tag.trim());
                }
            }
            if (likedNovel.getAuthor() != null) {
                preferredAuthors.add(likedNovel.getAuthor());
            }
        }
        
        System.out.println("用户偏好标签: " + preferredTags);
        System.out.println("用户偏好作者: " + preferredAuthors);

        // 获取所有小说
        List<Novel> allNovels = novelRepository.findAll();
        
        // 先用标签和作者过滤，减少需要做语义分析的小说数量
        List<Novel> candidateNovels = new ArrayList<>();
        for (Novel targetNovel : allNovels) {
            if (targetNovel.getSummary() == null) {
                continue;
            }
            
            // 检查用户是否已经阅读过该小说
            boolean hasRead = userReviews.stream()
                    .anyMatch(review -> review.getNovelId().equals(targetNovel.getNovelId()));
            
            if (hasRead) {
                continue;
            }
            
            // 检查是否有匹配的标签或作者
            boolean hasMatchingTag = false;
            if (targetNovel.getTags() != null) {
                String[] novelTags = targetNovel.getTags().split(",");
                for (String tag : novelTags) {
                    if (preferredTags.contains(tag.trim())) {
                        hasMatchingTag = true;
                        break;
                    }
                }
            }
            
            boolean hasMatchingAuthor = false;
            if (targetNovel.getAuthor() != null && preferredAuthors.contains(targetNovel.getAuthor())) {
                hasMatchingAuthor = true;
            }
            
            // 只有匹配标签或作者的小说才进入候选列表
            if (hasMatchingTag || hasMatchingAuthor) {
                candidateNovels.add(targetNovel);
            }
        }
        
        System.out.println("所有小说数: " + allNovels.size() + ", 过滤后候选数: " + candidateNovels.size());
        
        return recommendByContentBased(userId, candidateNovels, limit);
    }

    /**
     * 分析小说内容，生成主题和标签
     * @param novel 小说对象
     * @return 语义分析结果
     */
    public String analyzeNovelSemantics(Novel novel) {
        if (novel.getSummary() == null) {
            return ""; // 没有摘要内容，无法分析
        }

        String content = limitContentLength(novel.getSummary(), 1000);
        return aiService.analyzeNovelContent(content);
    }

    /**
     * 限制内容长度，避免API调用限制
     * @param content 原始内容
     * @param maxLength 最大长度
     * @return 限制后的内容
     */
    private String limitContentLength(String content, int maxLength) {
        if (content == null) {
            return "";
        }
        return content.length() > maxLength ? content.substring(0, maxLength) : content;
    }
}