package com.novel.recommendation.service;

import com.novel.recommendation.entity.User;
import java.util.Map;

public interface AuthService {
    Map<String, Object> login(String username, String password);
    Map<String, Object> wechatLogin(String code, Map<String, String> userInfo);
    User register(User user);
}