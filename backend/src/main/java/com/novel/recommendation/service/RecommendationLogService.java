package com.novel.recommendation.service;

import com.novel.recommendation.entity.RecommendationLog;
import java.util.List;

public interface RecommendationLogService {
    RecommendationLog saveLog(RecommendationLog log);
    List<RecommendationLog> getAllLogs(int page, int size);
    List<RecommendationLog> getLogsByUserId(Long userId, int page, int size);
    List<RecommendationLog> getLogsByStrategy(RecommendationLog.RecommendationStrategy strategy, int page, int size);
    RecommendationLog getLogById(Long id);
    void deleteLog(Long id);
}