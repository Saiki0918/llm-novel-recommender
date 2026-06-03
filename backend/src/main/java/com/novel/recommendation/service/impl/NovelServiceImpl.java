package com.novel.recommendation.service.impl;

import com.novel.recommendation.entity.Novel;
import com.novel.recommendation.repository.NovelRepository;
import com.novel.recommendation.service.NovelService;
import com.novel.recommendation.service.RatingCalculationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class NovelServiceImpl implements NovelService {

    @Autowired
    private NovelRepository novelRepository;
    
    @Autowired
    private RatingCalculationService ratingCalculationService;
    @Override
    public List<Novel> getAllNovels(int page, int size) {
        List<Novel> novels = novelRepository.findAll(PageRequest.of(page, size)).getContent();
        return novels;
    }

    @Override
    public List<Novel> getAllNovelsOrderByClick(int page, int size) {
        List<Novel> novels = novelRepository.findByOrderByTotalClickDesc(PageRequest.of(page, size));
        return novels;
    }

    @Override
    public List<Novel> getAllNovelsOrderByRecommend(int page, int size) {
        List<Novel> novels = novelRepository.findByOrderByTotalRecommendDesc(PageRequest.of(page, size));
        return novels;
    }

    @Override
    public Novel getNovelById(Integer id) {
        return novelRepository.findById(id).orElse(null);
    }

    @Override
    public Novel getNovelByNovelId(Long novelId) {
        return novelRepository.findByNovelId(novelId);
    }

    @Override
    public List<Novel> searchNovelsByTitle(String title) {
        return novelRepository.findByTitleContainingIgnoreCase(title);
    }

    @Override
    public List<Novel> searchNovelsByAuthor(String author) {
        return novelRepository.findByAuthorContainingIgnoreCase(author);
    }

    @Override
    public List<Novel> getNovelsByStatus(String status) {
        return novelRepository.findByStatus(status);
    }
    
    @Override
    public List<Novel> getNovelsByStatus(String status, int page, int size) {
        List<Novel> novels = novelRepository.findByStatus(status, PageRequest.of(page, size));
        return novels;
    }

    @Override
    public List<Novel> getTopClickNovels() {
        List<Novel> novels = novelRepository.findTop10ByOrderByTotalClickDesc();
        return novels;
    }

    @Override
    public List<Novel> getTopClickNovels(int page, int size) {
        List<Novel> novels = novelRepository.findByOrderByTotalClickDesc(PageRequest.of(page, size));
        return novels;
    }

    @Override
    public List<Novel> getTopRecommendNovels() {
        List<Novel> novels = novelRepository.findTop10ByOrderByTotalRecommendDesc();
        return novels;
    }
    
    @Override
    public List<Novel> getTopRecommendNovels(int page, int size) {
        List<Novel> novels = novelRepository.findByOrderByTotalRecommendDesc(PageRequest.of(page, size));
        return novels;
    }
    
    @Override
    public List<Novel> getTopRiseNovels(int page, int size) {
        // 飙升榜暂时按点击量降序排序，后续可根据需要调整排序规则
        List<Novel> novels = novelRepository.findByOrderByTotalClickDesc(PageRequest.of(page, size));
        return novels;
    }

    @Override
    public List<Novel> searchNovelsByKeyword(String keyword) {
        return novelRepository.searchNovelsByKeyword(keyword);
    }
    
    @Override
    public List<Novel> searchNovelsByKeyword(String keyword, int page, int size) {
        List<Novel> novels = novelRepository.searchNovelsByKeyword(keyword, PageRequest.of(page, size));
        return novels;
    }
    
    @Override
    public List<Novel> getNovelsByTagId(Integer tagId, int page, int size) {
        List<Novel> novels = novelRepository.findNovelsByNovelTagList_Tag_Id(tagId, PageRequest.of(page, size));
        return novels;
    }
    
    @Override
    public List<Novel> getNovelsByTagName(String tagName, int page, int size) {
        List<Novel> novels = novelRepository.findNovelsByTagNameOrderByCombinedHeatDesc(tagName, PageRequest.of(page, size));
        return novels;
    }

    @Override
    public List<Novel> getNovelsByTagIdOrderByCombinedHeat(Integer tagId, int page, int size) {
        List<Novel> novels = novelRepository.findNovelsByTagIdOrderByCombinedHeatDesc(tagId, PageRequest.of(page, size));
        return novels;
    }

    @Override
    public List<Novel> getNovelsByTagNameOrderByCombinedHeat(String tagName, int page, int size) {
        List<Novel> novels = novelRepository.findNovelsByTagNameOrderByCombinedHeatDesc(tagName, PageRequest.of(page, size));
        return novels;
    }

    @Override
    public List<Novel> getNovelsByTagIdAndStatusOrderByCombinedHeat(Integer tagId, String status, int page, int size) {
        List<Novel> novels = novelRepository.findNovelsByTagIdAndStatusOrderByCombinedHeatDesc(tagId, status, PageRequest.of(page, size));
        return novels;
    }

    @Override
    public List<Novel> getNovelsByTagNameAndStatusOrderByCombinedHeat(String tagName, String status, int page, int size) {
        List<Novel> novels = novelRepository.findNovelsByTagNameAndStatusOrderByCombinedHeatDesc(tagName, status, PageRequest.of(page, size));
        return novels;
    }
    
    @Override
    public List<Novel> getNovelsByTagIdOrderByClick(Integer tagId, int page, int size) {
        List<Novel> novels = novelRepository.findNovelsByNovelTagList_Tag_IdOrderByTotalClickDesc(tagId, PageRequest.of(page, size));
        return novels;
    }
    
    @Override
    public List<Novel> getNovelsByTagIdOrderByRecommend(Integer tagId, int page, int size) {
        List<Novel> novels = novelRepository.findNovelsByNovelTagList_Tag_IdOrderByTotalRecommendDesc(tagId, PageRequest.of(page, size));
        return novels;
    }
    
    @Override
    public List<Novel> getNovelsByTagNameOrderByClick(String tagName, int page, int size) {
        List<Novel> novels = novelRepository.findNovelsByNovelTagList_Tag_NameIgnoreCaseOrderByTotalClickDesc(tagName, PageRequest.of(page, size));
        return novels;
    }
    
    @Override
    public List<Novel> getNovelsByTagNameOrderByRecommend(String tagName, int page, int size) {
        List<Novel> novels = novelRepository.findNovelsByNovelTagList_Tag_NameIgnoreCaseOrderByTotalRecommendDesc(tagName, PageRequest.of(page, size));
        return novels;
    }
    
    @Override
    public List<Novel> getNovelsByTagIdAndStatus(Integer tagId, String status, int page, int size) {
        List<Novel> novels = novelRepository.findNovelsByNovelTagList_Tag_IdAndStatus(tagId, status, PageRequest.of(page, size));
        return novels;
    }
    
    @Override
    public List<Novel> getNovelsByTagNameAndStatus(String tagName, String status, int page, int size) {
        List<Novel> novels = novelRepository.findNovelsByNovelTagList_Tag_NameIgnoreCaseAndStatus(tagName, status, PageRequest.of(page, size));
        return novels;
    }
    
    @Override
    public List<Novel> getNovelsByTagIdAndStatusOrderByClick(Integer tagId, String status, int page, int size) {
        List<Novel> novels = novelRepository.findNovelsByNovelTagList_Tag_IdAndStatusOrderByTotalClickDesc(tagId, status, PageRequest.of(page, size));
        return novels;
    }
    
    @Override
    public List<Novel> getNovelsByTagIdAndStatusOrderByRecommend(Integer tagId, String status, int page, int size) {
        List<Novel> novels = novelRepository.findNovelsByNovelTagList_Tag_IdAndStatusOrderByTotalRecommendDesc(tagId, status, PageRequest.of(page, size));
        return novels;
    }
    
    @Override
    public List<Novel> getNovelsByTagNameAndStatusOrderByClick(String tagName, String status, int page, int size) {
        List<Novel> novels = novelRepository.findNovelsByNovelTagList_Tag_NameIgnoreCaseAndStatusOrderByTotalClickDesc(tagName, status, PageRequest.of(page, size));
        return novels;
    }
    
    @Override
    public List<Novel> getNovelsByTagNameAndStatusOrderByRecommend(String tagName, String status, int page, int size) {
        List<Novel> novels = novelRepository.findNovelsByNovelTagList_Tag_NameIgnoreCaseAndStatusOrderByTotalRecommendDesc(tagName, status, PageRequest.of(page, size));
        return novels;
    }
    
    @Override
    public List<Novel> getNovelsByStatusOrderByClick(String status, int page, int size) {
        List<Novel> novels = novelRepository.findByStatusOrderByTotalClickDesc(status, PageRequest.of(page, size));
        return novels;
    }
    
    @Override
    public List<Novel> getNovelsByStatusOrderByRecommend(String status, int page, int size) {
        List<Novel> novels = novelRepository.findByStatusOrderByTotalRecommendDesc(status, PageRequest.of(page, size));
        return novels;
    }

    @Override
    public Novel saveNovel(Novel novel) {
        // 如果没有novelId，自动生成一个
        if (novel.getNovelId() == null) {
            Long newNovelId = generateUniqueNovelId();
            novel.setNovelId(newNovelId);
        }
        return novelRepository.save(novel);
    }

    private Long generateUniqueNovelId() {
        // 生成格式：时间戳后6位 + 3位随机数 = 9位数字
        long timestamp = System.currentTimeMillis();
        String timestampStr = String.valueOf(timestamp);
        String suffix = timestampStr.substring(timestampStr.length() - 6);
        
        // 生成3位随机数
        int random = (int) (Math.random() * 900) + 100;
        
        Long candidateId = Long.parseLong(suffix + random);
        
        // 检查是否已存在，如果存在则重新生成
        Novel existing = novelRepository.findByNovelId(candidateId);
        if (existing != null) {
            // 如果已存在，递归重新生成（增加时间戳偏移避免立即重复）
            try {
                Thread.sleep(1);
            } catch (InterruptedException e) {
                // 忽略
            }
            return generateUniqueNovelId();
        }
        
        return candidateId;
    }

    @Override
    public void deleteNovel(Integer id) {
        novelRepository.deleteById(id);
    }
    
    @Override
    public void increaseClickCount(Integer id) {
        Novel novel = getNovelById(id);
        if (novel != null) {
            Long currentClick = novel.getTotalClick() != null ? novel.getTotalClick() : 0;
            novel.setTotalClick(currentClick + 1);
            saveNovel(novel);
        }
    }
    
    @Override
    public void increaseClickCountByNovelId(Long novelId) {
        Novel novel = getNovelByNovelId(novelId);
        if (novel != null) {
            Long currentClick = novel.getTotalClick() != null ? novel.getTotalClick() : 0;
            novel.setTotalClick(currentClick + 1);
            saveNovel(novel);
        }
    }
    
    @Override
    public List<Novel> findSimilarNovels(Integer novelId, int limit) {
        Novel targetNovel = novelRepository.findById(novelId).orElse(null);
        return findSimilarNovelsInternal(targetNovel, limit);
    }
    
    @Override
    public List<Novel> findSimilarNovelsByNovelId(Long novelId, int limit) {
        Novel targetNovel = novelRepository.findByNovelId(novelId);
        return findSimilarNovelsInternal(targetNovel, limit);
    }
    
    // 内部公共方法
    private List<Novel> findSimilarNovelsInternal(Novel targetNovel, int limit) {
        if (targetNovel == null) return new ArrayList<>();
        
        List<Novel> allNovels = novelRepository.findAll();
        Map<Novel, Double> scores = new HashMap<>();
        
        Set<String> targetTags = parseTags(targetNovel.getTags());
        
        for (Novel novel : allNovels) {
            if (novel.getId().equals(targetNovel.getId())) continue;
            
            double score = 0;
            
            // 1. 作者相同加 50 分
            if (targetNovel.getAuthor() != null && novel.getAuthor() != null && 
                targetNovel.getAuthor().equals(novel.getAuthor())) {
                score += 50;
            }
            
            // 2. 标签相似度 Jaccard × 40 分
            Set<String> novelTags = parseTags(novel.getTags());
            Set<String> commonTags = new HashSet<>(targetTags);
            commonTags.retainAll(novelTags);
            Set<String> unionTags = new HashSet<>(targetTags);
            unionTags.addAll(novelTags);
            
            if (!unionTags.isEmpty()) {
                double jaccard = (double) commonTags.size() / unionTags.size();
                score += jaccard * 40;
            }
            
            // 3. 热度分：每1000点击+1分，每500推荐+1分，最高10分
            Long totalClick = novel.getTotalClick() != null ? novel.getTotalClick() : 0L;
            Long totalRecommend = novel.getTotalRecommend() != null ? novel.getTotalRecommend() : 0L;
            double hotScore = (totalClick / 1000.0) + (totalRecommend / 500.0);
            score += Math.min(hotScore, 10);
            
            // 4. 状态一致加5分
            if (targetNovel.getStatus() != null && novel.getStatus() != null && 
                targetNovel.getStatus().equals(novel.getStatus())) {
                score += 5;
            }
            
            scores.put(novel, score);
        }
        
        // 排序返回
        return scores.entrySet().stream()
            .sorted(Map.Entry.<Novel, Double>comparingByValue().reversed())
            .limit(limit)
            .map(Map.Entry::getKey)
            .collect(Collectors.toList());
    }
    
    // 辅助方法：解析标签
    private Set<String> parseTags(String tagsStr) {
        if (tagsStr == null || tagsStr.trim().isEmpty()) {
            return new HashSet<>();
        }
        return Arrays.stream(tagsStr.split(","))
            .map(String::trim)
            .filter(tag -> !tag.isEmpty())
            .collect(Collectors.toSet());
    }
}