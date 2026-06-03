package com.novel.recommendation.service;

import com.novel.recommendation.entity.UserPreference;

public interface UserPreferenceService {
    UserPreference getPreferenceByUserId(Long userId);
    UserPreference savePreference(UserPreference preference);
    void deletePreference(Long userId);
    UserPreference updateUserTags(Long userId, String tags);
}