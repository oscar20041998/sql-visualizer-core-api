package com.app.sqlvisualizer_core_api.domain.ai.controller;

import com.app.sqlvisualizer_core_api.domain.ai.dto.*;
import com.app.sqlvisualizer_core_api.domain.ai.service.AiService;
import com.app.sqlvisualizer_core_api.domain.ai.service.DocsConsultantService;
import com.app.sqlvisualizer_core_api.domain.ai.service.SpeechService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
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
    private final DocsConsultantService docsConsultantService;
    private final SpeechService speechService;

    @PostMapping(value = "/generate", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<AiResponse> generate(@RequestBody AiRequest request) {
        String content = aiService.generate(
            request.getProvider(),
            request.getModelId(),
            request.getMessages(),
            request.getBaseUrl(),
            request.getTemperature(),
            request.getMaxTokens(),
            request.getJsonMode()
        );
        return ResponseEntity.ok(new AiResponse(content));
    }

    @PostMapping(value = "/generate/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> generateStream(@RequestBody AiRequest request) {
        return aiService.stream(
            request.getProvider(),
            request.getModelId(),
            request.getMessages(),
            request.getBaseUrl(),
            request.getTemperature(),
            request.getMaxTokens()
        );
    }

    @PostMapping(value = "/embed", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<AiEmbedResponse> embed(@RequestBody AiEmbedRequest request) {
        List<Double> embedding = aiService.embed(request.getText());
        return ResponseEntity.ok(AiEmbedResponse.builder().embedding(embedding).build());
    }

    @PostMapping(value = "/docs-context", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<DocsContextResponse> docsContext(@RequestBody DocsContextRequest request) {
        DocsContextResponse response = docsConsultantService.getContext(request.getQuestion());
        return ResponseEntity.ok(response);
    }

    @PostMapping(value = "/speech", produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    public ResponseEntity<byte[]> speech(@RequestBody SpeechRequest request) {
        byte[] audioData = speechService.generateSpeech(
            request.getText(),
            request.getLocale(),
            request.getModel(),
            request.getVoice()
        );
        return ResponseEntity.ok()
            .header("Content-Type", "audio/mpeg")
            .header("X-Speech-Engine", "TTS")
            .body(audioData);
    }

    @Data
    public static class AiRequest {
        private String provider;
        private String modelId;
        private List<AiService.AiMessage> messages;
        private String baseUrl;
        private Double temperature;
        private Integer maxTokens;
        private Boolean jsonMode;
    }

    @Data
    @RequiredArgsConstructor
    public static class AiResponse {
        private final String content;
    }
}
