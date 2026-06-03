package com.novel.recommendation.service.impl;

import com.novel.recommendation.entity.UserRating;
import com.novel.recommendation.entity.Novel;
import com.novel.recommendation.repository.UserRatingRepository;
import com.novel.recommendation.service.UserRatingService;
import com.novel.recommendation.service.NovelService;
import com.novel.recommendation.service.RatingCalculationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class UserRatingServiceImpl implements UserRatingService {

    @Autowired
    private UserRatingRepository userRatingRepository;
    
    @Autowired
    private NovelService novelService;
    
    @Autowired
    private RatingCalculationService ratingCalculationService;

    @Override
    public List<UserRating> getAllRatings(int page, int size) {
        return userRatingRepository.findAll(PageRequest.of(page, size)).getContent();
    }

    @Override
    public UserRating getRatingById(Long id) {
        return userRatingRepository.findById(id).orElse(null);
    }

    @Override
    public UserRating getRatingByUserIdAndNovelId(Long userId, Long novelId) {
        return userRatingRepository.findByUserIdAndNovelId(userId, novelId);
    }

    @Override
    public List<UserRating> getRatingsByUserId(Long userId) {
        return userRatingRepository.findByUserId(userId);
    }

    @Override
    public List<UserRating> getRatingsByNovelId(Long novelId) {
        return userRatingRepository.findByNovelId(novelId);
    }

    @Override
    public UserRating saveRating(UserRating rating) {
        UserRating savedRating = userRatingRepository.save(rating);
        
        // 更新小说推荐度
        if (rating.getNovel() != null) {
            Novel novel = novelService.getNovelById(rating.getNovel().getId());
            if (novel != null) {
                ratingCalculationService.updateNovelRecommendDegree(novel, rating.getRating());
                novelService.saveNovel(novel);
            }
        }
        
        return savedRating;
    }

    @Override
    public void deleteRating(Long id) {
        userRatingRepository.deleteById(id);
    }
}