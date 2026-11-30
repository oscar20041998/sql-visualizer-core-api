package com.app.sqlvisualizer_core_api.domain.user.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserSettingsDTO {
    private String theme;
    private String locale;
    private String defaultDialect;
    private Boolean autoAnalyze;
    private String graphLayout;
    private String nodeSpacing;
    private String edgeStyle;
    private String accentColor;
    private Boolean performanceMode;
    
    @JsonProperty("aiConfig")
    private AiConfigDTO aiConfig;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AiConfigDTO {
        private String provider;
        private Map<String, String> baseUrls;
        private String ollamaModel;
        private String modelId;
        private Double temperature;
        private String systemPrompt;
        private Map<String, Integer> contextTokens;
        private Map<String, Integer> maxOutputTokens;
        private Integer batchConcurrency;
        private String speechVoiceGender;
    }
}
