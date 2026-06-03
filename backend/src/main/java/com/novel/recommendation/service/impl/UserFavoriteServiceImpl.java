package com.novel.recommendation.service.impl;

import com.novel.recommendation.entity.UserFavorite;
import com.novel.recommendation.repository.UserFavoriteRepository;
import com.novel.recommendation.service.UserFavoriteService;
import com.novel.recommendation.service.UserService;
import com.novel.recommendation.service.NovelService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import java.util.Date;
import java.util.List;

@Service
public class UserFavoriteServiceImpl implements UserFavoriteService {

    @Autowired
    private UserFavoriteRepository userFavoriteRepository;
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private NovelService novelService;

    @Override
    public List<UserFavorite> getAllFavorites(int page, int size) {
        return userFavoriteRepository.findAll(PageRequest.of(page, size)).getContent();
    }

    @Override
    public UserFavorite getFavoriteById(Long id) {
        return userFavoriteRepository.findById(id).orElse(null);
    }

    @Override
    public UserFavorite getFavoriteByUserIdAndNovelId(Long userId, Long novelId) {
        return userFavoriteRepository.findByUserIdAndNovelId(userId, novelId);
    }

    @Override
    public List<UserFavorite> getFavoritesByUserId(Long userId) {
        return userFavoriteRepository.findByUserId(userId);
    }

    @Override
    public UserFavorite saveFavorite(UserFavorite favorite) {
        return userFavoriteRepository.save(favorite);
    }

    @Override
    public UserFavorite saveFavorite(Long userId, Integer novelId) {
        // 创建UserFavorite对象
        UserFavorite favorite = new UserFavorite();
        favorite.setUserId(userId);
        favorite.setNovelId(novelId.longValue());
        return userFavoriteRepository.save(favorite);
    }

    @Override
    public void deleteFavorite(Long id) {
        userFavoriteRepository.deleteById(id);
    }

    @Override
    public void deleteFavoriteByUserIdAndNovelId(Long userId, Long novelId) {
        UserFavorite favorite = userFavoriteRepository.findByUserIdAndNovelId(userId, novelId);
        if (favorite != null) {
            userFavoriteRepository.delete(favorite);
        }
    }

    @Override
    public boolean existsByUserIdAndNovelId(Long userId, Long novelId) {
        return userFavoriteRepository.existsByUserIdAndNovelId(userId, novelId);
    }
}