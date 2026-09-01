package com.app.sqlvisualizer_core_api.domain.ai.dto;

import lombok.Data;

@Data
public class AiEmbedRequest {
    private String provider;
    private String modelId;
    private String text;
    private String baseUrl;
}
