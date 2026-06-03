package com.novel.recommendation.repository;

import com.novel.recommendation.entity.Novel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface NovelRepository extends JpaRepository<Novel, Integer> {
    Novel findByNovelId(Long novelId);
    List<Novel> findByTitleContainingIgnoreCase(String title);
    List<Novel> findByAuthorContainingIgnoreCase(String author);
    List<Novel> findByStatus(String status);
    List<Novel> findByStatus(String status, org.springframework.data.domain.Pageable pageable);
    List<Novel> findTop10ByOrderByTotalClickDesc();
    List<Novel> findByOrderByTotalClickDesc(org.springframework.data.domain.Pageable pageable);
    List<Novel> findTop10ByOrderByTotalRecommendDesc();
    List<Novel> findTop50ByOrderByTotalRecommendDesc();
    List<Novel> findByOrderByTotalRecommendDesc(org.springframework.data.domain.Pageable pageable);
    List<Novel> findByOrderByTotalClickDescTotalRecommendDesc(org.springframework.data.domain.Pageable pageable);
    
    // 根据标签ID获取小说，按点击量降序
    List<Novel> findNovelsByNovelTagList_Tag_IdOrderByTotalClickDesc(Integer tagId, org.springframework.data.domain.Pageable pageable);
    
    // 根据标签ID获取小说，按推荐度降序
    List<Novel> findNovelsByNovelTagList_Tag_IdOrderByTotalRecommendDesc(Integer tagId, org.springframework.data.domain.Pageable pageable);
    
    // 根据标签名称获取小说，按点击量降序
    List<Novel> findNovelsByNovelTagList_Tag_NameIgnoreCaseOrderByTotalClickDesc(String tagName, org.springframework.data.domain.Pageable pageable);
    
    // 根据标签名称获取小说，按推荐度降序
    List<Novel> findNovelsByNovelTagList_Tag_NameIgnoreCaseOrderByTotalRecommendDesc(String tagName, org.springframework.data.domain.Pageable pageable);
    
    // 综合搜索，根据标题或作者搜索
    @Query("SELECT n FROM Novel n WHERE LOWER(n.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(n.author) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Novel> searchNovelsByKeyword(String keyword);
    
    // 带分页的综合搜索
    @Query("SELECT n FROM Novel n WHERE LOWER(n.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(n.author) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Novel> searchNovelsByKeyword(String keyword, org.springframework.data.domain.Pageable pageable);
    
    // 根据标签ID获取小说，带分页
    List<Novel> findNovelsByNovelTagList_Tag_Id(Integer tagId, org.springframework.data.domain.Pageable pageable);
    
    // 根据标签名称获取小说，带分页
    List<Novel> findNovelsByNovelTagList_Tag_NameIgnoreCase(String tagName, org.springframework.data.domain.Pageable pageable);

    // 根据标签ID获取小说，按综合热度（点击量+推荐量×2）降序
    @Query("SELECT n FROM Novel n JOIN n.novelTagList nt JOIN nt.tag t WHERE t.id = :tagId ORDER BY (n.totalClick + n.totalRecommend * 2) DESC")
    List<Novel> findNovelsByTagIdOrderByCombinedHeatDesc(Integer tagId, org.springframework.data.domain.Pageable pageable);

    // 根据标签名称获取小说，按综合热度（点击量+推荐量×2）降序
    @Query("SELECT n FROM Novel n JOIN n.novelTagList nt JOIN nt.tag t WHERE LOWER(t.name) = LOWER(:tagName) ORDER BY (n.totalClick + n.totalRecommend * 2) DESC")
    List<Novel> findNovelsByTagNameOrderByCombinedHeatDesc(String tagName, org.springframework.data.domain.Pageable pageable);

    // 根据标签ID和状态获取小说，按综合热度（点击量+推荐量×2）降序
    @Query("SELECT n FROM Novel n JOIN n.novelTagList nt JOIN nt.tag t WHERE t.id = :tagId AND n.status = :status ORDER BY (n.totalClick + n.totalRecommend * 2) DESC")
    List<Novel> findNovelsByTagIdAndStatusOrderByCombinedHeatDesc(Integer tagId, String status, org.springframework.data.domain.Pageable pageable);

    // 根据标签名称和状态获取小说，按综合热度（点击量+推荐量×2）降序
    @Query("SELECT n FROM Novel n JOIN n.novelTagList nt JOIN nt.tag t WHERE LOWER(t.name) = LOWER(:tagName) AND n.status = :status ORDER BY (n.totalClick + n.totalRecommend * 2) DESC")
    List<Novel> findNovelsByTagNameAndStatusOrderByCombinedHeatDesc(String tagName, String status, org.springframework.data.domain.Pageable pageable);
    
    // 根据标签ID和状态获取小说，带分页
    List<Novel> findNovelsByNovelTagList_Tag_IdAndStatus(Integer tagId, String status, org.springframework.data.domain.Pageable pageable);
    
    // 根据标签名称和状态获取小说，带分页
    List<Novel> findNovelsByNovelTagList_Tag_NameIgnoreCaseAndStatus(String tagName, String status, org.springframework.data.domain.Pageable pageable);
    
    // 根据状态获取小说，带排序
    List<Novel> findByStatusOrderByTotalClickDescTotalRecommendDesc(String status, org.springframework.data.domain.Pageable pageable);
    
    // 根据状态获取小说，按点击量降序
    List<Novel> findByStatusOrderByTotalClickDesc(String status, org.springframework.data.domain.Pageable pageable);
    
    // 根据状态获取小说，按推荐度降序
    List<Novel> findByStatusOrderByTotalRecommendDesc(String status, org.springframework.data.domain.Pageable pageable);
    
    // 根据标签ID和状态获取小说，按点击量降序
    List<Novel> findNovelsByNovelTagList_Tag_IdAndStatusOrderByTotalClickDesc(Integer tagId, String status, org.springframework.data.domain.Pageable pageable);
    
    // 根据标签ID和状态获取小说，按推荐度降序
    List<Novel> findNovelsByNovelTagList_Tag_IdAndStatusOrderByTotalRecommendDesc(Integer tagId, String status, org.springframework.data.domain.Pageable pageable);
    
    // 根据标签名称和状态获取小说，按点击量降序
    List<Novel> findNovelsByNovelTagList_Tag_NameIgnoreCaseAndStatusOrderByTotalClickDesc(String tagName, String status, org.springframework.data.domain.Pageable pageable);
    
    // 根据标签名称和状态获取小说，按推荐度降序
    List<Novel> findNovelsByNovelTagList_Tag_NameIgnoreCaseAndStatusOrderByTotalRecommendDesc(String tagName, String status, org.springframework.data.domain.Pageable pageable);
}