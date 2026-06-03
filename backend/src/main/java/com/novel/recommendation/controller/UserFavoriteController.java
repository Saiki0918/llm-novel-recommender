package com.novel.recommendation.controller;

import com.novel.recommendation.entity.UserFavorite;
import com.novel.recommendation.service.UserFavoriteService;
import com.novel.recommendation.service.UserService;
import com.novel.recommendation.service.NovelService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/favorites")
@CrossOrigin(origins = "*")
public class UserFavoriteController {

    @Autowired
    private UserFavoriteService userFavoriteService;

    @Autowired
    private UserService userService;

    @Autowired
    private NovelService novelService;

    @Autowired
    private com.novel.recommendation.repository.UserFavoriteRepository userFavoriteRepository;

    @GetMapping
    public ResponseEntity<List<UserFavorite>> getAllFavorites(@RequestParam(defaultValue = "0") int page, 
                                                              @RequestParam(defaultValue = "10") int size) {
        List<UserFavorite> favorites = userFavoriteService.getAllFavorites(page, size);
        return new ResponseEntity<>(favorites, HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserFavorite> getFavoriteById(@PathVariable Long id) {
        UserFavorite favorite = userFavoriteService.getFavoriteById(id);
        if (favorite != null) {
            return new ResponseEntity<>(favorite, HttpStatus.OK);
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    @GetMapping("/user/{userId}/novel/{novelId}")
    public ResponseEntity<UserFavorite> getFavoriteByUserIdAndNovelId(@PathVariable Long userId, @PathVariable Long novelId) {
        UserFavorite favorite = userFavoriteService.getFavoriteByUserIdAndNovelId(userId, novelId);
        if (favorite != null) {
            return new ResponseEntity<>(favorite, HttpStatus.OK);
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<UserFavorite>> getFavoritesByUserId(@PathVariable Long userId) {
        List<UserFavorite> favorites = userFavoriteService.getFavoritesByUserId(userId);
        return new ResponseEntity<>(favorites, HttpStatus.OK);
    }

    @PostMapping
    public ResponseEntity<UserFavorite> createFavorite(@RequestBody Map<String, Object> requestData) {
        try {
            System.out.println("=== 创建收藏开始 ===");
            System.out.println("请求数据: " + requestData);
            
            // 从请求数据中提取userId和novelId
            Long userId = null;
            Long novelId = null;
            
            // 尝试从不同的键名中获取userId
            if (requestData.containsKey("userId")) {
                Object userIdObj = requestData.get("userId");
                System.out.println("userIdObj类型: " + userIdObj.getClass().getName());
                if (userIdObj instanceof Number) {
                    userId = ((Number) userIdObj).longValue();
                } else if (userIdObj instanceof String) {
                    userId = Long.parseLong((String) userIdObj);
                }
            } else if (requestData.containsKey("user_id")) {
                Object userIdObj = requestData.get("user_id");
                System.out.println("user_idObj类型: " + userIdObj.getClass().getName());
                if (userIdObj instanceof Number) {
                    userId = ((Number) userIdObj).longValue();
                } else if (userIdObj instanceof String) {
                    userId = Long.parseLong((String) userIdObj);
                }
            }
            
            // 尝试从不同的键名中获取novelId
            if (requestData.containsKey("novelId")) {
                Object novelIdObj = requestData.get("novelId");
                System.out.println("novelIdObj类型: " + novelIdObj.getClass().getName());
                if (novelIdObj instanceof Number) {
                    novelId = ((Number) novelIdObj).longValue();
                } else if (novelIdObj instanceof String) {
                    novelId = Long.parseLong((String) novelIdObj);
                }
            } else if (requestData.containsKey("novel_id")) {
                Object novelIdObj = requestData.get("novel_id");
                System.out.println("novel_idObj类型: " + novelIdObj.getClass().getName());
                if (novelIdObj instanceof Number) {
                    novelId = ((Number) novelIdObj).longValue();
                } else if (novelIdObj instanceof String) {
                    novelId = Long.parseLong((String) novelIdObj);
                }
            }
            
            // 验证userId和novelId是否存在
            if (userId == null || novelId == null) {
                System.out.println("userId或novelId缺失");
                System.out.println("userId: " + userId);
                System.out.println("novelId: " + novelId);
                return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
            }
            
            System.out.println("提取的userId: " + userId);
            System.out.println("提取的novelId: " + novelId);
            
            // 创建UserFavorite对象
            System.out.println("准备创建UserFavorite对象");
            UserFavorite favorite = new UserFavorite();
            favorite.setUserId(userId);
            favorite.setNovelId(novelId);
            System.out.println("UserFavorite对象创建成功: " + favorite.getUserId() + ", " + favorite.getNovelId());
            
            System.out.println("准备保存收藏");
            // 直接保存收藏，不检查用户和小说是否存在
            UserFavorite savedFavorite = userFavoriteRepository.save(favorite);
            System.out.println("收藏保存成功: " + savedFavorite);
            return new ResponseEntity<>(savedFavorite, HttpStatus.CREATED);
        } catch (Exception e) {
            System.out.println("=== 创建收藏异常 ===");
            System.out.println("异常类型: " + e.getClass().getName());
            System.out.println("异常消息: " + e.getMessage());
            System.out.println("异常堆栈:");
            e.printStackTrace();
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteFavorite(@PathVariable Long id) {
        UserFavorite existingFavorite = userFavoriteService.getFavoriteById(id);
        if (existingFavorite != null) {
            userFavoriteService.deleteFavorite(id);
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    @DeleteMapping("/user/{userId}/novel/{novelId}")
    public ResponseEntity<Void> deleteFavoriteByUserIdAndNovelId(@PathVariable Long userId, @PathVariable Long novelId) {
        userFavoriteService.deleteFavoriteByUserIdAndNovelId(userId, novelId);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @GetMapping("/exists/user/{userId}/novel/{novelId}")
    public ResponseEntity<Boolean> existsByUserIdAndNovelId(@PathVariable Long userId, @PathVariable Long novelId) {
        boolean exists = userFavoriteService.existsByUserIdAndNovelId(userId, novelId);
        return new ResponseEntity<>(exists, HttpStatus.OK);
    }
}