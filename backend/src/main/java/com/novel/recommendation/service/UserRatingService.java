package com.novel.recommendation.service;

import com.novel.recommendation.entity.UserRating;
import java.util.List;

public interface UserRatingService {
    List<UserRating> getAllRatings(int page, int size);
    UserRating getRatingById(Long id);
    UserRating getRatingByUserIdAndNovelId(Long userId, Long novelId);
    List<UserRating> getRatingsByUserId(Long userId);
    List<UserRating> getRatingsByNovelId(Long novelId);
    UserRating saveRating(UserRating rating);
    void deleteRating(Long id);
}