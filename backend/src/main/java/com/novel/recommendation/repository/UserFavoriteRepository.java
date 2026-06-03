package com.novel.recommendation.repository;

import com.novel.recommendation.entity.UserFavorite;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface UserFavoriteRepository extends JpaRepository<UserFavorite, Long> {
    UserFavorite findByUserIdAndNovelId(Long userId, Long novelId);
    List<UserFavorite> findByUserId(Long userId);
    boolean existsByUserIdAndNovelId(Long userId, Long novelId);
}
