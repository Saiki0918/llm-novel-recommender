package com.novel.recommendation.service;

import com.novel.recommendation.entity.UserReview;
import java.util.List;

public interface UserReviewService {
    List<UserReview> getAllReviews(int page, int size);
    UserReview getReviewById(Integer id);
    List<UserReview> getReviewsByUserId(Long userId);
    List<UserReview> getReviewsByNovelId(Long novelId);
    List<UserReview> getRecentReviewsByNovelId(Long novelId);
    UserReview saveReview(UserReview review);
    void deleteReview(Integer id);
}