package com.novel.recommendation.service.impl;

import com.novel.recommendation.entity.UserReview;
import com.novel.recommendation.repository.UserReviewRepository;
import com.novel.recommendation.service.CommentSentimentAnalyzer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class CommentSentimentAnalyzerImpl implements CommentSentimentAnalyzer {

    @Autowired
    private UserReviewRepository userReviewRepository;

    // 情感关键词词典
    private static final Set<String> POSITIVE_WORDS = new HashSet<>(Arrays.asList(
            "好看", "精彩", "喜欢", "棒", "赞", "推荐", "优秀", "出色", "感人", "经典",
            "神作", "完美", "满意", "期待", "精彩", "过瘾", "刺激", "引人入胜", "回味无穷"
    ));

    private static final Set<String> NEGATIVE_WORDS = new HashSet<>(Arrays.asList(
            "不好看", "无聊", "失望", "烂", "差", "垃圾", "恶心", "讨厌", "浪费时间", "难看",
            "糟糕", "狗血", "平淡", "枯燥", "拖沓", "混乱", "不合理", "失望透顶", "无法接受"
    ));

    @Override
    public SentimentType analyzeSentiment(UserReview review) {
        if (review == null || review.getComment() == null) {
            return SentimentType.NEUTRAL;
        }
        return analyzeSentiment(review.getComment());
    }

    @Override
    public SentimentType analyzeSentiment(String commentText) {
        if (commentText == null || commentText.trim().isEmpty()) {
            return SentimentType.NEUTRAL;
        }

        String lowerText = commentText.toLowerCase();
        int positiveCount = 0;
        int negativeCount = 0;

        // 统计情感词出现次数
        for (String word : POSITIVE_WORDS) {
            if (lowerText.contains(word)) {
                positiveCount++;
            }
        }

        for (String word : NEGATIVE_WORDS) {
            if (lowerText.contains(word)) {
                negativeCount++;
            }
        }

        // 确定情感类型
        if (positiveCount > negativeCount) {
            return SentimentType.POSITIVE;
        } else if (negativeCount > positiveCount) {
            return SentimentType.NEGATIVE;
        } else {
            return SentimentType.NEUTRAL;
        }
    }

    @Override
    public Map<Integer, SentimentType> analyzeSentiments(List<UserReview> reviews) {
        Map<Integer, SentimentType> result = new HashMap<>();
        for (UserReview review : reviews) {
            result.put(review.getId(), analyzeSentiment(review));
        }
        return result;
    }

    @Override
    public double calculateNovelSentimentScore(Integer novelId) {
        List<UserReview> reviews = userReviewRepository.findByNovelId(novelId);
        if (reviews.isEmpty()) {
            return 0.5; // 默认中性
        }

        Map<SentimentType, Long> sentimentCounts = reviews.stream()
                .map(this::analyzeSentiment)
                .collect(Collectors.groupingBy(sentiment -> sentiment, Collectors.counting()));

        long positive = sentimentCounts.getOrDefault(SentimentType.POSITIVE, 0L);
        long neutral = sentimentCounts.getOrDefault(SentimentType.NEUTRAL, 0L);
        long negative = sentimentCounts.getOrDefault(SentimentType.NEGATIVE, 0L);
        long total = reviews.size();

        // 计算情感评分：正面为1，中性为0.5，负面为0
        return (positive * 1.0 + neutral * 0.5 + negative * 0.0) / total;
    }
}