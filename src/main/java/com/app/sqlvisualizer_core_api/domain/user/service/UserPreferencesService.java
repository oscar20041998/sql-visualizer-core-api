package com.app.sqlvisualizer_core_api.domain.user.service;

import com.app.sqlvisualizer_core_api.domain.user.dto.UpdateSettingsRequest;
import com.app.sqlvisualizer_core_api.domain.user.dto.UserSettingsDTO;
import com.app.sqlvisualizer_core_api.domain.user.entity.DashboardSettings;
import com.app.sqlvisualizer_core_api.domain.user.entity.User;
import com.app.sqlvisualizer_core_api.domain.user.repository.DashboardSettingsRepository;
import com.app.sqlvisualizer_core_api.domain.user.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserPreferencesService {

    private final DashboardSettingsRepository dashboardSettingsRepository;
    private final UserRepository userRepository;
    private final ObjectMapper objectMapper;

    public UserSettingsDTO getSettings(UUID userId) {
        User user = userRepository.findById(userId).orElseThrow();
        DashboardSettings settings = dashboardSettingsRepository.findByUserId(userId)
                .orElseGet(() -> createDefaultSettings(user));

        return mapToDTO(settings);
    }

    public UserSettingsDTO updateSettings(UUID userId, UpdateSettingsRequest request) {
        User user = userRepository.findById(userId).orElseThrow();
        DashboardSettings settings = dashboardSettingsRepository.findByUserId(userId)
                .orElseGet(() -> createDefaultSettings(user));

        if (request.getTheme() != null) {
            settings.setTheme(request.getTheme());
        }
        if (request.getLocale() != null) {
            settings.setLocale(request.getLocale());
        }
        if (request.getDefaultDialect() != null) {
            settings.setDefaultDialect(request.getDefaultDialect());
        }
        if (request.getAutoAnalyze() != null) {
            settings.setAutoAnalyze(request.getAutoAnalyze());
        }
        if (request.getGraphLayout() != null) {
            settings.setGraphLayout(request.getGraphLayout());
        }
        if (request.getNodeSpacing() != null) {
            settings.setNodeSpacing(request.getNodeSpacing());
        }
        if (request.getEdgeStyle() != null) {
            settings.setEdgeStyle(request.getEdgeStyle());
        }
        if (request.getAccentColor() != null) {
            settings.setAccentColor(request.getAccentColor());
        }
        if (request.getPerformanceMode() != null) {
            settings.setPerformanceMode(request.getPerformanceMode());
        }
        if (request.getAiConfig() != null) {
            try {
                settings.setAiConfigJson(objectMapper.writeValueAsString(request.getAiConfig()));
            } catch (Exception e) {
                throw new RuntimeException("Failed to serialize AI config", e);
            }
        }

        DashboardSettings updated = dashboardSettingsRepository.save(settings);
        return mapToDTO(updated);
    }

    private DashboardSettings createDefaultSettings(User user) {
        DashboardSettings settings = DashboardSettings.builder()
                .user(user)
                .theme("dark")
                .locale("en")
                .defaultDialect("postgresql")
                .autoAnalyze(false)
                .graphLayout("dagre")
                .nodeSpacing("normal")
                .edgeStyle("smooth")
                .accentColor("#6ee7f7")
                .performanceMode(false)
                .build();

        Map<String, Object> defaultAiConfig = new HashMap<>();
        defaultAiConfig.put("provider", "openai");
        defaultAiConfig.put("modelId", "gpt-4o");
        defaultAiConfig.put("temperature", 0.1);
        defaultAiConfig.put("systemPrompt", "You are a SQL expert assistant.");

        try {
            settings.setAiConfigJson(objectMapper.writeValueAsString(defaultAiConfig));
        } catch (Exception e) {
            throw new RuntimeException("Failed to serialize default AI config", e);
        }
        
        return dashboardSettingsRepository.save(settings);
    }

    private UserSettingsDTO mapToDTO(DashboardSettings settings) {
        UserSettingsDTO.AiConfigDTO aiConfig = null;
        if (settings.getAiConfigJson() != null) {
            try {
                aiConfig = objectMapper.readValue(settings.getAiConfigJson(), UserSettingsDTO.AiConfigDTO.class);
            } catch (Exception e) {
                throw new RuntimeException("Failed to deserialize AI config", e);
            }
        }

        return UserSettingsDTO.builder()
                .theme(settings.getTheme())
                .locale(settings.getLocale())
                .defaultDialect(settings.getDefaultDialect())
                .autoAnalyze(settings.getAutoAnalyze())
                .graphLayout(settings.getGraphLayout())
                .nodeSpacing(settings.getNodeSpacing())
                .edgeStyle(settings.getEdgeStyle())
                .accentColor(settings.getAccentColor())
                .performanceMode(settings.getPerformanceMode())
                .aiConfig(aiConfig)
                .build();
    }
}
