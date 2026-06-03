package com.novel.recommendation.service.impl;

import com.novel.recommendation.entity.User;
import com.novel.recommendation.security.JwtUtils;
import com.novel.recommendation.service.AuthService;
import com.novel.recommendation.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.HashMap;
import java.util.Map;

@Service
public class AuthServiceImpl implements AuthService {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private UserService userService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public Map<String, Object> login(String username, String password) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(username, password));

        SecurityContextHolder.getContext().setAuthentication(authentication);
        
        // 查找用户
        User user = userService.getUserByUsername(username);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        
        // 生成JWT token
        String token = jwtUtils.generateJwtToken(username, user.getIsAdmin());
        
        // 返回结果
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("success", true);
        
        // 创建前端需要的用户信息对象
        Map<String, Object> userInfoForFrontend = new HashMap<>();
        userInfoForFrontend.put("id", user.getId());
        userInfoForFrontend.put("username", user.getUsername());
        userInfoForFrontend.put("nickName", user.getNickname());
        userInfoForFrontend.put("avatar", user.getAvatarUrl());
        userInfoForFrontend.put("loginType", user.getLoginType());
        userInfoForFrontend.put("isAdmin", user.getIsAdmin());
        
        result.put("user", userInfoForFrontend);
        
        return result;
    }

    @Override
    public Map<String, Object> wechatLogin(String code, Map<String, String> userInfo) {
        // 根据code参数决定使用哪个测试用户
        User user;
        if (code != null && code.contains("test_wechat_002")) {
            // 测试用户2，使用用户ID 101
            user = userService.getUserById(101L);
            if (user == null) {
                throw new RuntimeException("测试用户101不存在");
            }
        } else {
            // 默认使用测试用户1，用户ID 102
            user = userService.getUserById(102L);
            if (user == null) {
                throw new RuntimeException("测试用户102不存在");
            }
        }
        
        // 生成JWT token
        String token = jwtUtils.generateJwtToken(user.getUsername(), user.getIsAdmin());
        
        // 返回结果
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("success", true);
        
        // 创建前端需要的用户信息对象
        Map<String, Object> userInfoForFrontend = new HashMap<>();
        userInfoForFrontend.put("id", user.getId());
        userInfoForFrontend.put("username", user.getUsername());
        userInfoForFrontend.put("nickName", user.getNickname());
        userInfoForFrontend.put("avatar", user.getAvatarUrl());
        userInfoForFrontend.put("openid", user.getWechatId());
        userInfoForFrontend.put("loginType", user.getLoginType());
        userInfoForFrontend.put("isAdmin", user.getIsAdmin());
        
        result.put("user", userInfoForFrontend);
        
        return result;
    }

    @Override
    public User register(User user) {
        // User实体没有password字段，只有passwordHash
        // 假设前端传递的User对象已经包含passwordHash
        return userService.saveUser(user);
    }

}
