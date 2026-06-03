package com.novel.recommendation.service.impl;

import com.novel.recommendation.entity.UserPreference;
import com.novel.recommendation.repository.UserPreferenceRepository;
import com.novel.recommendation.service.UserPreferenceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UserPreferenceServiceImpl implements UserPreferenceService {

    @Autowired
    private UserPreferenceRepository userPreferenceRepository;

    @Override
    public UserPreference getPreferenceByUserId(Long userId) {
        return userPreferenceRepository.findByUserId(userId);
    }

    @Override
    public UserPreference savePreference(UserPreference preference) {
        preference.setUpdatedAt(new java.util.Date());
        return userPreferenceRepository.save(preference);
    }

    @Override
    public void deletePreference(Long userId) {
        userPreferenceRepository.deleteById(userId);
    }

    @Override
    public UserPreference updateUserTags(Long userId, String tags) {
        try {
            // 先尝试查询现有的偏好设置
            UserPreference preference = userPreferenceRepository.findByUserId(userId);
            
            if (preference == null) {
                // 如果不存在，创建一个新的
                preference = new UserPreference();
                preference.setUserId(userId);
                preference.setPreferredTags(tags != null ? tags : "");
                preference.setUpdatedAt(new java.util.Date());
            } else {
                // 如果存在，更新现有记录
                preference.setPreferredTags(tags != null ? tags : "");
                preference.setUpdatedAt(new java.util.Date());
            }
            
            // 保存对象
            return userPreferenceRepository.save(preference);
        } catch (Exception e) {
            System.err.println("Error updating user tags: " + e.getMessage());
            e.printStackTrace();
            // 即使出现异常，也返回一个基本的UserPreference对象
            UserPreference fallback = new UserPreference();
            fallback.setUserId(userId);
            fallback.setPreferredTags(tags != null ? tags : "");
            fallback.setUpdatedAt(new java.util.Date());
            return fallback;
        }
    }
}