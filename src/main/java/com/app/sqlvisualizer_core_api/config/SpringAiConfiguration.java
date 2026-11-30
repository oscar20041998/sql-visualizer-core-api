package com.app.sqlvisualizer_core_api.config;

import com.app.sqlvisualizer_core_api.domain.history.service.QueryHistoryEmbeddingClient;
import org.springframework.ai.document.MetadataMode;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.openai.OpenAiEmbeddingModel;
import org.springframework.ai.openai.OpenAiEmbeddingOptions;
import org.springframework.ai.openai.api.OpenAiApi;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.retry.support.RetryTemplate;
import org.springframework.util.Assert;
import org.springframework.web.client.ResponseErrorHandler;
import org.springframework.web.client.RestClient;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class SpringAiConfiguration {

    @Bean
    public QueryHistoryEmbeddingClient queryHistoryEmbeddingClient(
            @Value("${spring.ai.aiportal.base-url:}") String baseUrl,
            @Value("${spring.ai.aiportal.embeddings.api-key:}") String apiKey,
            RestClient.Builder restClientBuilder,
            WebClient.Builder webClientBuilder,
            RetryTemplate retryTemplate,
            ResponseErrorHandler responseErrorHandler
    ) {
        Assert.hasText(baseUrl, "AI Portal base URL must be configured");
        Assert.hasText(apiKey, "AI Portal API key must be configured");

        OpenAiApi api = new OpenAiApi(
                baseUrl,
                apiKey,
                restClientBuilder,
                webClientBuilder,
                responseErrorHandler
        );
        OpenAiEmbeddingOptions options = OpenAiEmbeddingOptions.builder()
                .withModel(QueryHistoryEmbeddingClient.MODEL_ID)
                .build();
        EmbeddingModel embeddingModel = new OpenAiEmbeddingModel(
                api,
                MetadataMode.NONE,
                options,
                retryTemplate
        );
        return new QueryHistoryEmbeddingClient(embeddingModel);
    }
}
