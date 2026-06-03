package com.novel.recommendation.repository;

import com.novel.recommendation.entity.UserReview;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface UserReviewRepository extends JpaRepository<UserReview, Integer> {
    List<UserReview> findByUserId(Long userId);
    List<UserReview> findByNovelId(Integer novelId);
    List<UserReview> findTop10ByNovelIdOrderByCreatedAtDesc(Integer novelId);
}