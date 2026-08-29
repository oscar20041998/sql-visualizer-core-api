package com.app.sqlvisualizer_core_api.config;

import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SpringAiConfiguration {

    // These beans are usually auto-configured by Spring Boot starters,
    // but we can customize them here if needed.

    // If multiple providers are present, we might need to specify @Primary
    // or use specific bean names.
}
