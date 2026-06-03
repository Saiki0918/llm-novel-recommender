package com.novel.recommendation.repository;

import com.novel.recommendation.entity.UserRating;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface UserRatingRepository extends JpaRepository<UserRating, Long> {
    UserRating findByUserIdAndNovelId(Long userId, Long novelId);
    List<UserRating> findByUserId(Long userId);
    List<UserRating> findByNovelId(Long novelId);
}