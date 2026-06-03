package com.novel.recommendation.service;

import com.novel.recommendation.entity.Novel;
import java.util.List;

public interface NovelService {
    List<Novel> getAllNovels(int page, int size);
    Novel getNovelById(Integer id);
    Novel getNovelByNovelId(Long novelId);
    List<Novel> searchNovelsByTitle(String title);
    List<Novel> searchNovelsByAuthor(String author);
    List<Novel> getNovelsByStatus(String status);
    List<Novel> getNovelsByStatus(String status, int page, int size);
    List<Novel> getTopClickNovels();
    List<Novel> getTopClickNovels(int page, int size);
    List<Novel> getTopRecommendNovels();
    List<Novel> getTopRecommendNovels(int page, int size);
    List<Novel> getTopRiseNovels(int page, int size);
    List<Novel> searchNovelsByKeyword(String keyword);
    List<Novel> searchNovelsByKeyword(String keyword, int page, int size);
    List<Novel> getAllNovelsOrderByClick(int page, int size);
    List<Novel> getAllNovelsOrderByRecommend(int page, int size);
    List<Novel> getNovelsByTagId(Integer tagId, int page, int size);
    List<Novel> getNovelsByTagName(String tagName, int page, int size);
    List<Novel> getNovelsByTagIdOrderByClick(Integer tagId, int page, int size);
    List<Novel> getNovelsByTagIdOrderByRecommend(Integer tagId, int page, int size);
    List<Novel> getNovelsByTagNameOrderByClick(String tagName, int page, int size);
    List<Novel> getNovelsByTagNameOrderByRecommend(String tagName, int page, int size);
    List<Novel> getNovelsByTagIdOrderByCombinedHeat(Integer tagId, int page, int size);
    List<Novel> getNovelsByTagNameOrderByCombinedHeat(String tagName, int page, int size);
    List<Novel> getNovelsByTagIdAndStatus(Integer tagId, String status, int page, int size);
    List<Novel> getNovelsByTagNameAndStatus(String tagName, String status, int page, int size);
    List<Novel> getNovelsByTagIdAndStatusOrderByClick(Integer tagId, String status, int page, int size);
    List<Novel> getNovelsByTagIdAndStatusOrderByRecommend(Integer tagId, String status, int page, int size);
    List<Novel> getNovelsByTagNameAndStatusOrderByClick(String tagName, String status, int page, int size);
    List<Novel> getNovelsByTagNameAndStatusOrderByRecommend(String tagName, String status, int page, int size);
    List<Novel> getNovelsByTagIdAndStatusOrderByCombinedHeat(Integer tagId, String status, int page, int size);
    List<Novel> getNovelsByTagNameAndStatusOrderByCombinedHeat(String tagName, String status, int page, int size);
    List<Novel> getNovelsByStatusOrderByClick(String status, int page, int size);
    List<Novel> getNovelsByStatusOrderByRecommend(String status, int page, int size);
    Novel saveNovel(Novel novel);
    void deleteNovel(Integer id);
    void increaseClickCount(Integer id);
    void increaseClickCountByNovelId(Long novelId);
    List<Novel> findSimilarNovels(Integer novelId, int limit);
    List<Novel> findSimilarNovelsByNovelId(Long novelId, int limit);
}