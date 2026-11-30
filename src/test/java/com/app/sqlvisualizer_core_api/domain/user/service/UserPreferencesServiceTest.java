package com.app.sqlvisualizer_core_api.domain.user.service;

import com.app.sqlvisualizer_core_api.domain.user.dto.UserSettingsDTO;
import com.app.sqlvisualizer_core_api.domain.user.entity.DashboardSettings;
import com.app.sqlvisualizer_core_api.domain.user.entity.User;
import com.app.sqlvisualizer_core_api.domain.user.repository.DashboardSettingsRepository;
import com.app.sqlvisualizer_core_api.domain.user.repository.UserRepository;
import com.app.sqlvisualizer_core_api.domain.user.service.impl.UserPreferencesServiceImpl;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserPreferencesServiceTest {

    @Mock
    private DashboardSettingsRepository dashboardSettingsRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserPreferencesServiceImpl service;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void getSettingsCreatesAndReturnsRequestedDefaults() {
        UserPreferencesServiceImpl preferencesService = new UserPreferencesServiceImpl(
                dashboardSettingsRepository,
                userRepository,
                objectMapper
        );
        User user = User.builder()
                .id(UUID.randomUUID())
                .username("test-user")
                .email("test@example.com")
                .passwordHash("hash")
                .build();
        when(userRepository.findById(user.getId())).thenReturn(Optional.of(user));
        when(dashboardSettingsRepository.findByUserId(user.getId())).thenReturn(Optional.empty());
        when(dashboardSettingsRepository.save(any(DashboardSettings.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        UserSettingsDTO settings = preferencesService.getSettings(user.getId());

        assertEquals("dark", settings.getTheme());
        assertEquals("en", settings.getLocale());
        assertEquals("mysql", settings.getDefaultDialect());
        assertEquals(false, settings.getAutoAnalyze());
        assertEquals("dagre", settings.getGraphLayout());
        assertEquals("normal", settings.getNodeSpacing());
        assertEquals("smooth", settings.getEdgeStyle());
        assertEquals("#6ee7f7", settings.getAccentColor());
        assertEquals(false, settings.getPerformanceMode());

        UserSettingsDTO.AiConfigDTO aiConfig = settings.getAiConfig();
        assertEquals("ollama", aiConfig.getProvider());
        assertEquals(Map.of(
                "ollama", "http://localhost:11434",
                "openai", "https://api.openai.com",
                "anthropic", "https://api.anthropic.com",
                "gemini", "https://generativelanguage.googleapis.com",
                "aiportal", "https://aiportalapi.stu-platform.live"
        ), aiConfig.getBaseUrls());
        assertEquals("qwen2.5-coder:3b", aiConfig.getOllamaModel());
        assertEquals("gpt-4o", aiConfig.getModelId());
        assertEquals(0.1, aiConfig.getTemperature());
        assertEquals("You are a SQL expert assistant. Explain SQL queries in plain, clear language: describe the purpose, tables involved, joins, filters, and the expected result set.",
                aiConfig.getSystemPrompt());
        assertEquals(Map.of(
                "ollama", 4096,
                "openai", 128000,
                "anthropic", 200000,
                "gemini", 1000000,
                "aiportal", 1000000
        ), aiConfig.getContextTokens());
        assertEquals(Map.of(
                "ollama", 1200,
                "openai", 4096,
                "anthropic", 4096,
                "gemini", 8192,
                "aiportal", 8192
        ), aiConfig.getMaxOutputTokens());
        assertEquals(2, aiConfig.getBatchConcurrency());
        assertEquals("female", aiConfig.getSpeechVoiceGender());
        verify(dashboardSettingsRepository).save(any(DashboardSettings.class));
    }
}
