package com.app.sqlvisualizer_core_api.domain.ai.service;

import lombok.Data;
import reactor.core.publisher.Flux;

import java.util.List;

public interface AiService {

    String generate(String provider, String modelId, List<AiMessage> messages, String baseUrl,
                    Double temperature, Integer maxTokens, Boolean jsonMode);

    Flux<String> stream(String provider, String modelId, List<AiMessage> messages, String baseUrl,
                        Double temperature, Integer maxTokens);

    List<Double> embed(String text);

    @Data
    class AiMessage {
        private String role;
        private String content;
    }
}
