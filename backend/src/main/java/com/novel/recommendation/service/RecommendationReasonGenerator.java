package com.novel.recommendation.service;

import com.novel.recommendation.entity.Novel;
import com.novel.recommendation.entity.User;
import java.util.List;

public interface RecommendationReasonGenerator {
    /**
     * 为单个小说生成推荐理由（使用大模型）
     * @param user 用户信息
     * @param novel 小说信息
     * @return 推荐理由
     */
    String generateReason(User user, Novel novel);

    /**
     * 为单个小说生成默认推荐理由（不使用大模型）
     * @param user 用户信息
     * @param novel 小说信息
     * @return 推荐理由
     */
    String generateDefaultReason(User user, Novel novel);

    /**
     * 为多个小说批量生成推荐理由（使用大模型）
     * @param user 用户信息
     * @param novels 小说列表
     * @return 小说ID与推荐理由的映射
     */
    List<String> generateReasons(User user, List<Novel> novels);

    /**
     * 为多个小说批量生成默认推荐理由（不使用大模型）
     * @param user 用户信息
     * @param novels 小说列表
     * @return 小说ID与推荐理由的映射
     */
    List<String> generateDefaultReasons(User user, List<Novel> novels);
}