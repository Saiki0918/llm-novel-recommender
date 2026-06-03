package com.novel.recommendation.service;

import com.novel.recommendation.entity.UserFavorite;
import java.util.List;

public interface UserFavoriteService {
    List<UserFavorite> getAllFavorites(int page, int size);
    UserFavorite getFavoriteById(Long id);
    UserFavorite getFavoriteByUserIdAndNovelId(Long userId, Long novelId);
    List<UserFavorite> getFavoritesByUserId(Long userId);
    UserFavorite saveFavorite(UserFavorite favorite);
    UserFavorite saveFavorite(Long userId, Integer novelId);
    void deleteFavorite(Long id);
    void deleteFavoriteByUserIdAndNovelId(Long userId, Long novelId);
    boolean existsByUserIdAndNovelId(Long userId, Long novelId);
}