package com.app.sqlvisualizer_core_api.domain.user.service;

import com.app.sqlvisualizer_core_api.domain.user.dto.UpdateSettingsRequest;
import com.app.sqlvisualizer_core_api.domain.user.dto.UserSettingsDTO;
import com.app.sqlvisualizer_core_api.domain.user.entity.DashboardSettings;
import com.app.sqlvisualizer_core_api.domain.user.entity.User;

import java.util.UUID;

public interface UserPreferencesService {

    UserSettingsDTO getSettings(UUID userId);

    UserSettingsDTO updateSettings(UUID userId, UpdateSettingsRequest request);

    DashboardSettings initializeDefaultSettings(User user);
}
