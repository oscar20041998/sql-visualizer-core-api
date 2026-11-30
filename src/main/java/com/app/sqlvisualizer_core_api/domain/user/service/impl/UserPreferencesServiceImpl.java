package com.app.sqlvisualizer_core_api.domain.user.service.impl;

import com.app.sqlvisualizer_core_api.domain.user.dto.UpdateSettingsRequest;
import com.app.sqlvisualizer_core_api.domain.user.dto.UserSettingsDTO;
import com.app.sqlvisualizer_core_api.domain.user.entity.DashboardSettings;
import com.app.sqlvisualizer_core_api.domain.user.entity.User;
import com.app.sqlvisualizer_core_api.domain.user.repository.DashboardSettingsRepository;
import com.app.sqlvisualizer_core_api.domain.user.repository.UserRepository;
import com.app.sqlvisualizer_core_api.domain.user.service.UserPreferencesService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserPreferencesServiceImpl implements UserPreferencesService {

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
            settings.setAiConfigJson(objectMapper.valueToTree(request.getAiConfig()));
        }

        DashboardSettings updated = dashboardSettingsRepository.save(settings);
        return mapToDTO(updated);
    }

    private DashboardSettings createDefaultSettings(User user) {
        DashboardSettings settings = DashboardSettings.builder()
                .user(user)
                .theme("dark")
                .locale("en")
                .defaultDialect("mysql")
                .autoAnalyze(false)
                .graphLayout("dagre")
                .nodeSpacing("normal")
                .edgeStyle("smooth")
                .accentColor("#6ee7f7")
                .performanceMode(false)
                .build();

        UserSettingsDTO.AiConfigDTO defaultAiConfig = UserSettingsDTO.AiConfigDTO.builder()
                .provider("ollama")
                .baseUrls(defaultBaseUrls())
                .ollamaModel("qwen2.5-coder:3b")
                .modelId("gpt-4o")
                .temperature(0.1)
                .systemPrompt("You are a SQL expert assistant. Explain SQL queries in plain, clear language: describe the purpose, tables involved, joins, filters, and the expected result set.")
                .contextTokens(Map.of(
                        "ollama", 4096,
                        "openai", 128000,
                        "anthropic", 200000,
                        "gemini", 1000000,
                        "aiportal", 1000000
                ))
                .maxOutputTokens(Map.of(
                        "ollama", 1200,
                        "openai", 4096,
                        "anthropic", 4096,
                        "gemini", 8192,
                        "aiportal", 8192
                ))
                .batchConcurrency(2)
                .speechVoiceGender("female")
                .build();
        settings.setAiConfigJson(objectMapper.valueToTree(defaultAiConfig));

        return dashboardSettingsRepository.save(settings);
    }

    public DashboardSettings initializeDefaultSettings(User user) {
        return dashboardSettingsRepository.findByUserId(user.getId())
                .orElseGet(() -> createDefaultSettings(user));
    }

    private Map<String, String> defaultBaseUrls() {
        Map<String, String> baseUrls = new HashMap<>();
        baseUrls.put("ollama", "http://localhost:11434");
        baseUrls.put("openai", "https://api.openai.com");
        baseUrls.put("anthropic", "https://api.anthropic.com");
        baseUrls.put("gemini", "https://generativelanguage.googleapis.com");
        baseUrls.put("aiportal", "https://aiportalapi.stu-platform.live");
        return baseUrls;
    }

    private UserSettingsDTO mapToDTO(DashboardSettings settings) {
        UserSettingsDTO.AiConfigDTO aiConfig = null;
        if (settings.getAiConfigJson() != null) {
            try {
                aiConfig = objectMapper.treeToValue(settings.getAiConfigJson(), UserSettingsDTO.AiConfigDTO.class);
            } catch (JsonProcessingException e) {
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
