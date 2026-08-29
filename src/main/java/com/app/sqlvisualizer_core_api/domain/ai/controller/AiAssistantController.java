package com.app.sqlvisualizer_core_api.domain.ai.controller;

import com.app.sqlvisualizer_core_api.domain.ai.service.AiService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import java.util.List;

@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
public class AiAssistantController {

    private final AiService aiService;

    @PostMapping(value = "/generate", produces = MediaType.APPLICATION_JSON_VALUE)
    public AiResponse generate(@RequestBody AiRequest request) {
        if (Boolean.TRUE.equals(request.getStream())) {
            throw new IllegalArgumentException("Use /generate/stream for streaming");
        }
        String content = aiService.generate(request.getMessages(), request.getTemperature(), request.getMaxTokens(), request.getJsonMode());
        return new AiResponse(content);
    }

    @PostMapping(value = "/generate", params = "stream=true", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> generateStream(@RequestBody AiRequest request) {
        return aiService.stream(request.getMessages(), request.getTemperature(), request.getMaxTokens());
    }

    @Data
    public static class AiRequest {
        private String provider;
        private String modelId;
        private List<AiService.AiMessage> messages;
        private Double temperature;
        private Integer maxTokens;
        private Boolean jsonMode;
        private Boolean stream;
    }

    @Data
    @RequiredArgsConstructor
    public static class AiResponse {
        private final String content;
    }
}
