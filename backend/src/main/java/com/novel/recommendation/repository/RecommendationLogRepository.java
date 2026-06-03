package com.novel.recommendation.repository;

import com.novel.recommendation.entity.RecommendationLog;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RecommendationLogRepository extends JpaRepository<RecommendationLog, Long> {
    List<RecommendationLog> findByUserId(Long userId, Pageable pageable);
    List<RecommendationLog> findByStrategy(RecommendationLog.RecommendationStrategy strategy, Pageable pageable);
}
