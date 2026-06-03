package com.novel.recommendation.service;

import com.novel.recommendation.entity.UserReview;
import java.util.List;
import java.util.Map;

public interface CommentSentimentAnalyzer {
    /**
     * 情感类型枚举
     */
    enum SentimentType {
        POSITIVE,    // 正面
        NEUTRAL,     // 中性
        NEGATIVE     // 负面
    }

    /**
     * 分析单条评论的情感
     * @param review 评论对象
     * @return 情感类型
     */
    SentimentType analyzeSentiment(UserReview review);

    /**
     * 分析单条评论的情感（仅文本）
     * @param commentText 评论文本
     * @return 情感类型
     */
    SentimentType analyzeSentiment(String commentText);

    /**
     * 批量分析评论情感
     * @param reviews 评论列表
     * @return 评论ID与情感类型的映射
     */
    Map<Integer, SentimentType> analyzeSentiments(List<UserReview> reviews);

    /**
     * 计算小说的总体情感评分
     * @param novelId 小说ID
     * @return 情感评分（0-1之间，1为最正面）
     */
    double calculateNovelSentimentScore(Integer novelId);
}