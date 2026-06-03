package com.novel.recommendation.service.impl;

import com.novel.recommendation.entity.UserReview;
import com.novel.recommendation.entity.User;
import com.novel.recommendation.entity.Novel;
import com.novel.recommendation.repository.UserReviewRepository;
import com.novel.recommendation.repository.UserRepository;
import com.novel.recommendation.service.UserReviewService;
import com.novel.recommendation.service.NovelService;
import com.novel.recommendation.service.RatingCalculationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class UserReviewServiceImpl implements UserReviewService {

    private static final Logger logger = LoggerFactory.getLogger(UserReviewServiceImpl.class);

    private final UserReviewRepository userReviewRepository;
    private final UserRepository userRepository;
    private final NovelService novelService;
    private final RatingCalculationService ratingCalculationService;
    
    @Autowired
    public UserReviewServiceImpl(UserReviewRepository userReviewRepository, UserRepository userRepository, NovelService novelService, RatingCalculationService ratingCalculationService) {
        this.userReviewRepository = userReviewRepository;
        this.userRepository = userRepository;
        this.novelService = novelService;
        this.ratingCalculationService = ratingCalculationService;
    }
    
    @Override
    public List<UserReview> getAllReviews(int page, int size) {
        List<UserReview> reviews = userReviewRepository.findAll(PageRequest.of(page, size)).getContent();
        return setReviewsUsernames(reviews);
    }

    @Override
    public UserReview getReviewById(Integer id) {
        UserReview review = userReviewRepository.findById(id).orElse(null);
        setReviewUsername(review);
        return review;
    }

    @Override
    public List<UserReview> getReviewsByUserId(Long userId) {
        List<UserReview> reviews = userReviewRepository.findByUserId(userId);
        return setReviewsUsernames(reviews);
    }

    @Override
    public List<UserReview> getReviewsByNovelId(Long novelId) {
        List<UserReview> reviews = userReviewRepository.findByNovelId(novelId.intValue());
        return setReviewsUsernames(reviews);
    }

    @Override
    public List<UserReview> getRecentReviewsByNovelId(Long novelId) {
        List<UserReview> reviews = userReviewRepository.findTop10ByNovelIdOrderByCreatedAtDesc(novelId.intValue());
        return setReviewsUsernames(reviews);
    }

    @Override
    public UserReview saveReview(UserReview review) {
        UserReview savedReview = userReviewRepository.save(review);
        setReviewUsername(savedReview);
        
        // 更新小说推荐度
        if (review.getNovelId() != null && review.getRating() != null) {
            try {
                logger.info("更新小说推荐度: novelId={}, rating={}", review.getNovelId(), review.getRating());
                Novel novel = novelService.getNovelByNovelId(review.getNovelId());
                if (novel != null) {
                    long oldRecommend = novel.getTotalRecommend() != null ? novel.getTotalRecommend() : 0;
                    ratingCalculationService.updateNovelRecommendDegree(novel, review.getRating());
                    long newRecommend = novel.getTotalRecommend() != null ? novel.getTotalRecommend() : 0;
                    logger.info("小说推荐度更新成功: novelId={}, oldRecommend={}, newRecommend={}", 
                               review.getNovelId(), oldRecommend, newRecommend);
                    novelService.saveNovel(novel);
                } else {
                    logger.warn("未找到小说: novelId={}", review.getNovelId());
                }
            } catch (Exception e) {
                // 记录错误，但不影响评论保存
                logger.error("更新小说推荐度失败: novelId={}, error={}", review.getNovelId(), e.getMessage());
            }
        }
        
        return savedReview;
    }

    @Override
    public void deleteReview(Integer id) {
        // 获取要删除的评论，用于更新推荐度
        UserReview review = userReviewRepository.findById(id).orElse(null);
        
        // 删除评论
        userReviewRepository.deleteById(id);
        
        // 更新小说推荐度（反向调整，减去之前增加的推荐度）
        if (review != null && review.getNovelId() != null && review.getRating() != null) {
            try {
                logger.info("删除评论后更新小说推荐度: novelId={}, rating={}", review.getNovelId(), review.getRating());
                Novel novel = novelService.getNovelByNovelId(review.getNovelId());
                if (novel != null) {
                    long oldRecommend = novel.getTotalRecommend() != null ? novel.getTotalRecommend() : 0;
                    
                    // 计算反向调整值（直接应用相反的变化）
                    // 对于删除操作，我们需要计算添加时的推荐度变化，然后应用相反的值
                    Long currentRecommend = novel.getTotalRecommend() != null ? novel.getTotalRecommend() : 0;
                    long recommendChange = 0;
                    
                    int rating = review.getRating();
                    if (rating >= 4) {
                        // 4-5星需要减去之前增加的推荐度
                        recommendChange = -(rating - 3); // 4星-1，5星-2
                    } else if (rating <= 2) {
                        // 1-2星需要减去之前减少的推荐度（相当于增加）
                        recommendChange = (3 - rating); // 2星+1，1星+2
                    }
                    
                    // 更新推荐度，确保不小于0
                    if (recommendChange != 0) {
                        novel.setTotalRecommend(Math.max(currentRecommend + recommendChange, 0));
                        long newRecommend = novel.getTotalRecommend() != null ? novel.getTotalRecommend() : 0;
                        logger.info("小说推荐度更新成功: novelId={}, oldRecommend={}, newRecommend={}", 
                                   review.getNovelId(), oldRecommend, newRecommend);
                        novelService.saveNovel(novel);
                    }
                } else {
                    logger.warn("未找到小说: novelId={}", review.getNovelId());
                }
            } catch (Exception e) {
                // 记录错误，但不影响评论删除
                logger.error("更新小说推荐度失败了", e);
            }
        }
    }
    
    // 辅助方法：为单个评论设置用户名
    private void setReviewUsername(UserReview review) {
        if (review != null && review.getUserId() != null) {
            Optional<User> userOpt = userRepository.findById(review.getUserId());
            userOpt.ifPresent(user -> review.setUsername(user.getUsername()));
        }
    }
    
    // 辅助方法：为评论列表设置用户名
    private List<UserReview> setReviewsUsernames(List<UserReview> reviews) {
        if (reviews.isEmpty()) {
            return reviews;
        }
        
        // 收集所有用户ID
        Set<Long> userIds = reviews.stream()
                .map(UserReview::getUserId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        
        // 批量查询用户信息
        Map<Long, String> userIdToUsernameMap = userRepository.findAllById(userIds)
                .stream()
                .collect(Collectors.toMap(User::getId, User::getUsername));
        
        // 设置用户名
        for (UserReview review : reviews) {
            if (review.getUserId() != null) {
                String username = userIdToUsernameMap.get(review.getUserId());
                if (username != null) {
                    review.setUsername(username);
                }
            }
        }
        
        return reviews;
    }
}