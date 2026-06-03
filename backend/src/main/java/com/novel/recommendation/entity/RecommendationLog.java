package com.novel.recommendation.entity;

import jakarta.persistence.*;
import java.util.Date;

@Entity
@Table(name = "recommendation_logs")
public class RecommendationLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "request_id", nullable = false, length = 64)
    private String requestId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RecommendationStrategy strategy;

    @Column(name = "recommended_novel_ids", nullable = false, columnDefinition = "text")
    private String recommendedNovelIds;

    @Column(columnDefinition = "text")
    private String context;

    @Column(name = "created_at", nullable = false, updatable = false)
    @Temporal(TemporalType.TIMESTAMP)
    private Date createdAt;

    public enum RecommendationStrategy {
        popular,
        tag_based,
        collaborative,
        content_based,
        hybrid,
        random
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getRequestId() {
        return requestId;
    }

    public void setRequestId(String requestId) {
        this.requestId = requestId;
    }

    public RecommendationStrategy getStrategy() {
        return strategy;
    }

    public void setStrategy(RecommendationStrategy strategy) {
        this.strategy = strategy;
    }

    public String getRecommendedNovelIds() {
        return recommendedNovelIds;
    }

    public void setRecommendedNovelIds(String recommendedNovelIds) {
        this.recommendedNovelIds = recommendedNovelIds;
    }

    public String getContext() {
        return context;
    }

    public void setContext(String context) {
        this.context = context;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }
}