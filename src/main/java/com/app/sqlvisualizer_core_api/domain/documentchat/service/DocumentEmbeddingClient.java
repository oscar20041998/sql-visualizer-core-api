package com.app.sqlvisualizer_core_api.domain.documentchat.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class DocumentEmbeddingClient {
    private static final Logger log = LoggerFactory.getLogger(DocumentEmbeddingClient.class);
    private final String baseUrl;
    private final String apiKey;
    private final RestClient client;

    public DocumentEmbeddingClient(@Value("${document-chat.embedding.base-url:}") String baseUrl,
                                   @Value("${document-chat.embedding.api-key:}") String apiKey) {
        this.baseUrl = baseUrl;
        this.apiKey = apiKey;
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(10));
        factory.setReadTimeout(Duration.ofSeconds(60));
        this.client = RestClient.builder().requestFactory(factory).build();
    }

    public String embed(String question) {
        if (baseUrl == null || baseUrl.isBlank()) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Document embedding service is not configured");
        }
        EmbeddingResponse response;
        try {
            response = client.post().uri(baseUrl.replaceAll("/+$", "") + "/embeddings")
                    .headers(headers -> { if (!apiKey.isBlank()) headers.setBearerAuth(apiKey); })
                    .body(Map.of("model", "BAAI/bge-small-en-v1.5",
                            "input", "Represent this sentence for searching relevant passages: " + question))
                    .retrieve().body(EmbeddingResponse.class);
        } catch (org.springframework.web.client.RestClientException ex) {
            log.error("Document embedding service failed", ex);
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Document embedding service failed", ex);
        }
        if (response == null || response.data() == null || response.data().size() != 1
                || response.data().get(0).embedding() == null || response.data().get(0).embedding().size() != 384
                || response.data().get(0).embedding().stream().anyMatch(value -> value == null || !Double.isFinite(value))
                || response.data().get(0).embedding().stream().allMatch(value -> value == 0.0)) {
            log.error("Document embedding service returned an invalid 384-dimensional vector");
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Document embedding service returned an invalid vector");
        }
        return response.data().get(0).embedding().stream().map(String::valueOf).collect(Collectors.joining(",", "[", "]"));
    }

    public record EmbeddingResponse(List<EmbeddingData> data) {}
    public record EmbeddingData(List<Double> embedding) {}
}
