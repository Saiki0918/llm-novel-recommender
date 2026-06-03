package com.novel.recommendation.repository;

import com.novel.recommendation.entity.NovelTag;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface NovelTagRepository extends JpaRepository<NovelTag, Integer> {
}