package com.novel.recommendation.service.impl;

import com.novel.recommendation.entity.Novel;
import com.novel.recommendation.entity.User;
import com.novel.recommendation.entity.UserPreference;
import com.novel.recommendation.entity.UserReview;
import com.novel.recommendation.repository.UserPreferenceRepository;
import com.novel.recommendation.repository.NovelRepository;
import com.novel.recommendation.repository.UserReviewRepository;
import com.novel.recommendation.service.AIService;
import com.novel.recommendation.service.RecommendationReasonGenerator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;

@Service
public class RecommendationReasonGeneratorImpl implements RecommendationReasonGenerator {

    @Autowired
    private UserPreferenceRepository userPreferenceRepository;

    @Autowired
    private UserReviewRepository userReviewRepository;

    @Autowired
    private NovelRepository novelRepository;

    @Autowired
    private AIService aiService;

    @Override
    public String generateReason(User user, Novel novel) {
        UserPreference preference = userPreferenceRepository.findByUserId(user.getId());
        
        // 获取用户的阅读历史
        List<UserReview> userReviews = userReviewRepository.findByUserId(user.getId());
        List<String> userHistorySummaries = userReviews.stream()
                .map(review -> {
                    Novel reviewedNovel = novelRepository.findById(review.getNovelId().intValue()).orElse(null);
                    return reviewedNovel != null && reviewedNovel.getSummary() != null 
                            ? reviewedNovel.getTitle() + ": " + reviewedNovel.getSummary() 
                            : reviewedNovel != null ? reviewedNovel.getTitle() : "";
                })
                .filter(summary -> !summary.isEmpty())
                .collect(java.util.stream.Collectors.toList());

        // 使用大模型生成个性化推荐理由
        try {
            // 构建用户历史阅读信息
            StringBuilder historyText = new StringBuilder();
            for (int i = 0; i < Math.min(5, userHistorySummaries.size()); i++) {
                historyText.append("\n- " + userHistorySummaries.get(i));
            }

            String aiReason = aiService.generateRecommendationReason(
                    user.getUsername(),
                    (preference != null ? preference.getPreferredTags() : "无"),
                    historyText.toString(),
                    novel.getTitle(),
                    novel.getAuthor(),
                    novel.getTags(),
                    novel.getSummary()
            );
            if (aiReason != null && !aiReason.isEmpty()) {
                return aiReason;
            }
        } catch (Exception e) {
            // 如果大模型调用失败，使用默认推荐理由
            e.printStackTrace();
        }

        // 默认推荐理由（备用方案）
        return generateDefaultReason(user, novel);
    }

    @Override
    public String generateDefaultReason(User user, Novel novel) {
        UserPreference preference = userPreferenceRepository.findByUserId(user.getId());
        
        // 默认推荐理由（不用大模型）
        StringBuilder reason = new StringBuilder();
        reason.append("推荐理由：");

        // 根据用户偏好的标签生成推荐理由
        if (preference != null && preference.getPreferredTags() != null && novel.getTags() != null) {
            String[] preferredTags = preference.getPreferredTags().split(",");
            for (String tag : preferredTags) {
                if (novel.getTags().contains(tag)) {
                    reason.append("这本小说包含您喜欢的标签\"").append(tag).append("\"，");
                    break;
                }
            }
        }

        // 根据小说的特点生成推荐理由
        reason.append("这是一本")
                .append(novel.getTags() != null ? novel.getTags() : "")
                .append("类小说，");

        if (novel.getAuthor() != null) {
            reason.append("作者是\"").append(novel.getAuthor()).append("\"，");
        }

        if (novel.getTotalClick() > 10000) {
            reason.append("已有").append(novel.getTotalClick()).append("人阅读，");
        }

        reason.append("相信您会喜欢！");

        // 移除最后一个逗号
        if (reason.length() > 0 && reason.charAt(reason.length() - 1) == '，') {
            reason.setCharAt(reason.length() - 1, '！');
        }

        return reason.toString();
    }

    @Override
    public List<String> generateReasons(User user, List<Novel> novels) {
        List<String> reasons = new ArrayList<>();
        for (Novel novel : novels) {
            reasons.add(generateReason(user, novel));
        }
        return reasons;
    }

    @Override
    public List<String> generateDefaultReasons(User user, List<Novel> novels) {
        List<String> reasons = new ArrayList<>();
        for (Novel novel : novels) {
            reasons.add(generateDefaultReason(user, novel));
        }
        return reasons;
    }
}