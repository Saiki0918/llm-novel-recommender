package com.novel.recommendation.controller;

import com.novel.recommendation.entity.User;
import com.novel.recommendation.service.AuthService;
import com.novel.recommendation.service.RecommendationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    @Autowired
    private AuthService authService;
    
    @Autowired
    private RecommendationService recommendationService;

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody Map<String, String> credentials) {
        String username = credentials.get("username");
        String password = credentials.get("password");

        Map<String, Object> result = authService.login(username, password);
        
        // 登录成功后，异步启动语义分析预加载
        if (result.containsKey("user")) {
            Object userObj = result.get("user");
            if (userObj instanceof Map) {
                @SuppressWarnings("unchecked")
                Map<String, Object> userMap = (Map<String, Object>) userObj;
                Object idObj = userMap.get("id");
                if (idObj instanceof Number) {
                    Long userId = ((Number) idObj).longValue();
                    String usernameVal = (String) userMap.get("username");
                    System.out.println("用户 " + usernameVal + " 登录成功，启动后台语义分析预加载...");
                    recommendationService.preloadSemanticRecommendation(userId, 10);
                }
            }
        }
        
        return new ResponseEntity<>(result, HttpStatus.OK);
    }

    @PostMapping("/wechat-login")
    public ResponseEntity<Map<String, Object>> wechatLogin(@RequestBody Map<String, Object> wechatData) {
        String code = (String) wechatData.get("code");
        @SuppressWarnings("unchecked")
        Map<String, String> userInfo = (Map<String, String>) wechatData.get("userInfo");

        Map<String, Object> result = authService.wechatLogin(code, userInfo);
        
        // 微信登录成功后，异步启动语义分析预加载
        if (result.containsKey("user")) {
            Object userObj = result.get("user");
            if (userObj instanceof Map) {
                @SuppressWarnings("unchecked")
                Map<String, Object> userMap = (Map<String, Object>) userObj;
                Object idObj = userMap.get("id");
                if (idObj instanceof Number) {
                    Long userId = ((Number) idObj).longValue();
                    String usernameVal = (String) userMap.get("username");
                    System.out.println("用户 " + usernameVal + " 微信登录成功，启动后台语义分析预加载...");
                    recommendationService.preloadSemanticRecommendation(userId, 10);
                }
            }
        }
        
        return new ResponseEntity<>(result, HttpStatus.OK);
    }

    @PostMapping("/register")
    public ResponseEntity<User> register(@RequestBody User user) {
        User registeredUser = authService.register(user);
        return new ResponseEntity<>(registeredUser, HttpStatus.CREATED);
    }
}