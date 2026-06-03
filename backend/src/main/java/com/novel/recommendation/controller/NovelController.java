package com.novel.recommendation.controller;

import com.novel.recommendation.entity.Novel;
import com.novel.recommendation.service.NovelService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.List;

@RestController
@RequestMapping("/novels")
@CrossOrigin(origins = "*")
public class NovelController {

    private static final Logger logger = LoggerFactory.getLogger(NovelController.class);

    @Autowired
    private NovelService novelService;

    @GetMapping
    public ResponseEntity<List<Novel>> getAllNovels(@RequestParam(defaultValue = "0") int page, 
                                                    @RequestParam(defaultValue = "10") int size,
                                                    @RequestParam(required = false) String status,
                                                    @RequestParam(defaultValue = "popular") String sort) {
        List<Novel> novels;
        if (status != null && !status.isEmpty()) {
            switch (sort) {
                case "click":
                    novels = novelService.getNovelsByStatusOrderByClick(status, page, size);
                    break;
                case "recommend":
                    novels = novelService.getNovelsByStatusOrderByRecommend(status, page, size);
                    break;
                default:
                    novels = novelService.getNovelsByStatus(status, page, size);
            }
        } else {
            switch (sort) {
                case "click":
                    novels = novelService.getAllNovelsOrderByClick(page, size);
                    break;
                case "recommend":
                    novels = novelService.getAllNovelsOrderByRecommend(page, size);
                    break;
                default:
                    novels = novelService.getAllNovels(page, size);
            }
        }
        return new ResponseEntity<>(novels, HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Novel> getNovelById(@PathVariable Integer id) {
        Novel novel = novelService.getNovelById(id);
        if (novel != null) {
            return new ResponseEntity<>(novel, HttpStatus.OK);
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    @GetMapping("/novel-id/{novelId}")
    public ResponseEntity<Novel> getNovelByNovelId(@PathVariable Long novelId) {
        Novel novel = novelService.getNovelByNovelId(novelId);
        if (novel != null) {
            return new ResponseEntity<>(novel, HttpStatus.OK);
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    @GetMapping("/search/title")
    public ResponseEntity<List<Novel>> searchNovelsByTitle(@RequestParam String title) {
        List<Novel> novels = novelService.searchNovelsByTitle(title);
        return new ResponseEntity<>(novels, HttpStatus.OK);
    }

    @GetMapping("/search/author")
    public ResponseEntity<List<Novel>> searchNovelsByAuthor(@RequestParam String author) {
        List<Novel> novels = novelService.searchNovelsByAuthor(author);
        return new ResponseEntity<>(novels, HttpStatus.OK);
    }
    
    @GetMapping("/search")
    public ResponseEntity<List<Novel>> searchNovelsByKeyword(@RequestParam String keyword, 
                                                           @RequestParam(defaultValue = "0") int page, 
                                                           @RequestParam(defaultValue = "10") int size) {
        List<Novel> novels = novelService.searchNovelsByKeyword(keyword, page, size);
        return new ResponseEntity<>(novels, HttpStatus.OK);
    }



    @GetMapping("/top/click")
    public ResponseEntity<List<Novel>> getTopClickNovels(@RequestParam(defaultValue = "0") int page, 
                                                       @RequestParam(defaultValue = "10") int size) {
        List<Novel> novels = novelService.getTopClickNovels(page, size);
        return new ResponseEntity<>(novels, HttpStatus.OK);
    }

    @GetMapping("/top/recommend")
    public ResponseEntity<List<Novel>> getTopRecommendNovels(@RequestParam(defaultValue = "0") int page, 
                                                           @RequestParam(defaultValue = "10") int size) {
        List<Novel> novels = novelService.getTopRecommendNovels(page, size);
        return new ResponseEntity<>(novels, HttpStatus.OK);
    }
    
    @GetMapping("/top/rise")
    public ResponseEntity<List<Novel>> getTopRiseNovels(@RequestParam(defaultValue = "0") int page, 
                                                     @RequestParam(defaultValue = "10") int size) {
        List<Novel> novels = novelService.getTopRiseNovels(page, size);
        return new ResponseEntity<>(novels, HttpStatus.OK);
    }
    
    @GetMapping("/status/{status}")
    public ResponseEntity<List<Novel>> getNovelsByStatus(@PathVariable String status, 
                                                           @RequestParam(defaultValue = "0") int page, 
                                                           @RequestParam(defaultValue = "10") int size) {
        List<Novel> novels = novelService.getNovelsByStatus(status, page, size);
        return new ResponseEntity<>(novels, HttpStatus.OK);
    }
    
    @GetMapping("/tag/{tagId}")
    public ResponseEntity<List<Novel>> getNovelsByTagId(@PathVariable Integer tagId, 
                                                      @RequestParam(defaultValue = "0") int page, 
                                                      @RequestParam(defaultValue = "10") int size,
                                                      @RequestParam(required = false) String status,
                                                      @RequestParam(defaultValue = "popular") String sort) {
        List<Novel> novels;
        if (status != null && !status.isEmpty()) {
            switch (sort) {
                case "click":
                    novels = novelService.getNovelsByTagIdAndStatusOrderByClick(tagId, status, page, size);
                    break;
                case "recommend":
                    novels = novelService.getNovelsByTagIdAndStatusOrderByRecommend(tagId, status, page, size);
                    break;
                default:
                    novels = novelService.getNovelsByTagIdAndStatusOrderByCombinedHeat(tagId, status, page, size);
            }
        } else {
            switch (sort) {
                case "click":
                    novels = novelService.getNovelsByTagIdOrderByClick(tagId, page, size);
                    break;
                case "recommend":
                    novels = novelService.getNovelsByTagIdOrderByRecommend(tagId, page, size);
                    break;
                default:
                    novels = novelService.getNovelsByTagIdOrderByCombinedHeat(tagId, page, size);
            }
        }
        return new ResponseEntity<>(novels, HttpStatus.OK);
    }
    
    @GetMapping("/tag/name/{tagName}")
    public ResponseEntity<List<Novel>> getNovelsByTagName(@PathVariable String tagName, 
                                                        @RequestParam(defaultValue = "0") int page, 
                                                        @RequestParam(defaultValue = "10") int size,
                                                        @RequestParam(required = false) String status,
                                                        @RequestParam(defaultValue = "popular") String sort) {
        List<Novel> novels;
        if (status != null && !status.isEmpty()) {
            switch (sort) {
                case "click":
                    novels = novelService.getNovelsByTagNameAndStatusOrderByClick(tagName, status, page, size);
                    break;
                case "recommend":
                    novels = novelService.getNovelsByTagNameAndStatusOrderByRecommend(tagName, status, page, size);
                    break;
                default:
                    novels = novelService.getNovelsByTagNameAndStatusOrderByCombinedHeat(tagName, status, page, size);
            }
        } else {
            switch (sort) {
                case "click":
                    novels = novelService.getNovelsByTagNameOrderByClick(tagName, page, size);
                    break;
                case "recommend":
                    novels = novelService.getNovelsByTagNameOrderByRecommend(tagName, page, size);
                    break;
                default:
                    novels = novelService.getNovelsByTagNameOrderByCombinedHeat(tagName, page, size);
            }
        }
        return new ResponseEntity<>(novels, HttpStatus.OK);
    }

    @Autowired
    private com.novel.recommendation.security.JwtUtils jwtUtils;

    private Boolean checkAdminPermission(String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return false;
        }
        String token = authHeader.substring(7);
        if (!jwtUtils.validateJwtToken(token)) {
            return false;
        }
        return jwtUtils.getIsAdminFromJwtToken(token);
    }

    @PostMapping
    public ResponseEntity<Novel> createNovel(@RequestHeader(value = "Authorization", required = false) String authHeader,
                                           @RequestBody Novel novel) {
        if (!checkAdminPermission(authHeader)) {
            return new ResponseEntity<>(HttpStatus.FORBIDDEN);
        }
        Novel savedNovel = novelService.saveNovel(novel);
        return new ResponseEntity<>(savedNovel, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Novel> updateNovel(@RequestHeader(value = "Authorization", required = false) String authHeader,
                                           @PathVariable Integer id, @RequestBody Novel novel) {
        if (!checkAdminPermission(authHeader)) {
            return new ResponseEntity<>(HttpStatus.FORBIDDEN);
        }
        Novel existingNovel = novelService.getNovelById(id);
        if (existingNovel != null) {
            novel.setId(id);
            // 保留原有的novelId和coverPath，防止被覆盖为null
            if (novel.getNovelId() == null) {
                novel.setNovelId(existingNovel.getNovelId());
            }
            if (novel.getCoverPath() == null || novel.getCoverPath().isEmpty()) {
                novel.setCoverPath(existingNovel.getCoverPath());
            }
            // 保留其他原有字段
            if (novel.getTotalClick() == null) {
                novel.setTotalClick(existingNovel.getTotalClick());
            }
            if (novel.getTotalRecommend() == null) {
                novel.setTotalRecommend(existingNovel.getTotalRecommend());
            }
            if (novel.getCreatedAt() == null) {
                novel.setCreatedAt(existingNovel.getCreatedAt());
            }
            Novel updatedNovel = novelService.saveNovel(novel);
            return new ResponseEntity<>(updatedNovel, HttpStatus.OK);
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteNovel(@RequestHeader(value = "Authorization", required = false) String authHeader,
                                           @PathVariable Integer id) {
        if (!checkAdminPermission(authHeader)) {
            return new ResponseEntity<>(HttpStatus.FORBIDDEN);
        }
        Novel existingNovel = novelService.getNovelById(id);
        if (existingNovel != null) {
            novelService.deleteNovel(id);
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }
    
    @PostMapping("/novel-id/{novelId}/click")
    public ResponseEntity<Void> increaseClickCount(@PathVariable Long novelId) {
        try {
            logger.info("增加小说点击量: novelId={}", novelId);
            novelService.increaseClickCountByNovelId(novelId);
            logger.info("小说点击量增加成功: novelId={}", novelId);
            return new ResponseEntity<>(HttpStatus.OK);
        } catch (Exception e) {
            logger.error("增加小说点击量失败: novelId={}, error={}", novelId, e.getMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    @PostMapping("/{id}/click")
    public ResponseEntity<Void> increaseClickCountById(@PathVariable Integer id) {
        try {
            logger.info("增加小说点击量: id={}", id);
            novelService.increaseClickCount(id);
            logger.info("小说点击量增加成功: id={}", id);
            return new ResponseEntity<>(HttpStatus.OK);
        } catch (Exception e) {
            logger.error("增加小说点击量失败: id={}, error={}", id, e.getMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    @GetMapping("/{id}/similar")
    public ResponseEntity<List<Novel>> getSimilarNovelsById(@PathVariable Integer id, 
                                                         @RequestParam(defaultValue = "5") int limit) {
        try {
            List<Novel> similarNovels = novelService.findSimilarNovels(id, limit);
            return new ResponseEntity<>(similarNovels, HttpStatus.OK);
        } catch (Exception e) {
            logger.error("获取相似小说失败: id={}, error={}", id, e.getMessage(), e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    @GetMapping("/novel-id/{novelId}/similar")
    public ResponseEntity<List<Novel>> getSimilarNovelsByNovelId(@PathVariable Long novelId, 
                                                         @RequestParam(defaultValue = "5") int limit) {
        try {
            List<Novel> similarNovels = novelService.findSimilarNovelsByNovelId(novelId, limit);
            return new ResponseEntity<>(similarNovels, HttpStatus.OK);
        } catch (Exception e) {
            logger.error("获取相似小说失败: novelId={}, error={}", novelId, e.getMessage(), e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
