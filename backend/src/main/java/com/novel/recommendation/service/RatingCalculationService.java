package com.novel.recommendation.service;

import com.novel.recommendation.entity.Novel;
import com.novel.recommendation.entity.UserRating;
import com.novel.recommendation.repository.UserRatingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RatingCalculationService {

    @Autowired
    private UserRatingRepository userRatingRepository;

    /**
     * 计算小说的综合评分
     * @param novel 小说对象
     * @return 综合评分（0-10分）
     */
    public double calculateNovelRating(Novel novel) {
        // 获取用户评分
        List<UserRating> userRatings = userRatingRepository.findByNovelId(novel.getId().longValue());
        
        // 基础评分：结合点击量和推荐度
        double baseRating = calculateBaseRating(novel);
        
        // 用户评分权重（根据评分数量调整）
        double userRatingWeight = calculateUserRatingWeight(userRatings.size());
        
        // 用户评分平均值
        double avgUserRating = calculateAverageUserRating(userRatings);
        
        // 综合评分 = 基础评分 * (1 - 用户评分权重) + 用户评分 * 用户评分权重
        double finalRating = baseRating * (1 - userRatingWeight) + avgUserRating * userRatingWeight;
        
        // 限制评分在0-10之间，并保留一位小数
        return Math.round(Math.min(Math.max(finalRating, 0), 10) * 10) / 10.0;
    }

    /**
     * 计算基础评分（基于推荐度与点击量的比例，使用调整后的sigmoid函数）
     * @param novel 小说对象
     * @return 基础评分（0-10分）
     */
    private double calculateBaseRating(Novel novel) {
        // 获取点击量和推荐度
        long totalClick = novel.getTotalClick() != null ? novel.getTotalClick() : 0;
        long totalRecommend = novel.getTotalRecommend() != null ? novel.getTotalRecommend() : 0;
        
        // 避免除以零
        if (totalClick == 0) {
            return 0;
        }
        
        // 计算推荐度与点击量的比例（推荐度占点击量的百分比）
        double recommendRatio = (double) totalRecommend / totalClick;
        
        // 使用调整后的sigmoid函数，确保热门小说能得到合理的高评分
        // 调整参数：中心在0.5%，放大500倍，确保点击量和推荐度高的小说能得到高评分
        double x = (recommendRatio - 0.005) * 500; // 中心在0.5%，放大500倍
        double sigmoidValue = 1 / (1 + Math.exp(-x)); // 映射到0-1
        double baseRating = sigmoidValue * 10; // 映射到0-10分
        
        // 确保最低评分不低于3分，避免出现0.1分的情况
        return Math.max(baseRating, 3);
    }

    /**
     * 计算用户评分权重
     * @param ratingCount 评分数量
     * @return 权重（0-1）
     */
    private double calculateUserRatingWeight(int ratingCount) {
        if (ratingCount == 0) {
            return 0;
        } else if (ratingCount < 10) {
            // 少量评分时，权重较低
            return ratingCount * 0.05;
        } else if (ratingCount < 50) {
            // 中等评分数量时，权重逐渐增加
            return 0.5 + (ratingCount - 10) * 0.0125;
        } else {
            // 大量评分时，权重稳定在较高水平
            return 0.9;
        }
    }

    /**
     * 计算用户评分平均值
     * @param userRatings 用户评分列表
     * @return 平均评分（0-10分）
     */
    private double calculateAverageUserRating(List<UserRating> userRatings) {
        if (userRatings.isEmpty()) {
            return 0;
        }
        
        // 计算评分总和，并考虑评分对推荐度的影响
        double totalRating = 0;
        for (UserRating rating : userRatings) {
            int score = rating.getRating() != null ? rating.getRating() : 0;
            totalRating += score;
        }
        
        return (totalRating / userRatings.size()) * 2; // 转换为0-10分
    }

    /**
     * 更新小说的推荐度
     * @param novel 小说对象
     * @param rating 新评分（1-5星）
     */
    public void updateNovelRecommendDegree(Novel novel, int rating) {
        Long currentRecommend = novel.getTotalRecommend() != null ? novel.getTotalRecommend() : 0;
        
        // 根据评分调整推荐度
        long recommendChange = 0;
        if (rating >= 4) {
            // 4-5星增加推荐度
            recommendChange = (rating - 3); // 4星+1，5星+2
        } else if (rating <= 2) {
            // 1-2星减少推荐度
            recommendChange = -(3 - rating); // 2星-1，1星-2
        }
        
        // 更新推荐度，确保不小于0
        novel.setTotalRecommend(Math.max(currentRecommend + recommendChange, 0));
    }
}