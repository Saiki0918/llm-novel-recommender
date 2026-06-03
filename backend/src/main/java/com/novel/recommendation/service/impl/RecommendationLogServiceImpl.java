package com.novel.recommendation.service.impl;

import com.novel.recommendation.entity.RecommendationLog;
import com.novel.recommendation.repository.RecommendationLogRepository;
import com.novel.recommendation.service.RecommendationLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RecommendationLogServiceImpl implements RecommendationLogService {

    @Autowired
    private RecommendationLogRepository recommendationLogRepository;

    @Override
    public RecommendationLog saveLog(RecommendationLog log) {
        return recommendationLogRepository.save(log);
    }

    @Override
    public List<RecommendationLog> getAllLogs(int page, int size) {
        return recommendationLogRepository.findAll(PageRequest.of(page, size)).getContent();
    }

    @Override
    public List<RecommendationLog> getLogsByUserId(Long userId, int page, int size) {
        return recommendationLogRepository.findByUserId(userId, PageRequest.of(page, size));
    }

    @Override
    public List<RecommendationLog> getLogsByStrategy(RecommendationLog.RecommendationStrategy strategy, int page, int size) {
        return recommendationLogRepository.findByStrategy(strategy, PageRequest.of(page, size));
    }

    @Override
    public RecommendationLog getLogById(Long id) {
        return recommendationLogRepository.findById(id).orElse(null);
    }

    @Override
    public void deleteLog(Long id) {
        recommendationLogRepository.deleteById(id);
    }
}