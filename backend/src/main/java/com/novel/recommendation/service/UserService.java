package com.novel.recommendation.service;

import com.novel.recommendation.entity.User;
import java.util.List;

public interface UserService {
    List<User> getAllUsers(int page, int size);
    User getUserById(Long id);
    User getUserByUsername(String username);
    User getUserByEmail(String email);
    User findByWechatId(String wechatId);
    User saveUser(User user);
    void deleteUser(Long id);
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
}