package com.app.sqlvisualizer_core_api.domain.ai.service;

import lombok.Data;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AiService {

    private final ChatModel chatModel;
    private final EmbeddingModel embeddingModel;

    public AiService(
            @Qualifier("openAiChatModel") ChatModel chatModel,
            EmbeddingModel embeddingModel) {
        this.chatModel = chatModel;
        this.embeddingModel = embeddingModel;
    }

    public String generate(String provider, String modelId, List<AiMessage> messages, String baseUrl, Double temperature, Integer maxTokens, Boolean jsonMode) {
        List<Message> springAiMessages = convertMessages(messages);
        
        OpenAiChatOptions options = OpenAiChatOptions.builder()
                .withTemperature(temperature != null ? temperature.floatValue() : 0.7f)
                .withMaxTokens(maxTokens)
                .withModel(modelId)
                .build();
        
        ChatResponse response = chatModel.call(new Prompt(springAiMessages, options));
        return response.getResult().getOutput().getContent();
    }

    public Flux<String> stream(String provider, String modelId, List<AiMessage> messages, String baseUrl, Double temperature, Integer maxTokens) {
        List<Message> springAiMessages = convertMessages(messages);
        
        OpenAiChatOptions options = OpenAiChatOptions.builder()
                .withTemperature(temperature != null ? temperature.floatValue() : 0.7f)
                .withMaxTokens(maxTokens)
                .withModel(modelId)
                .build();

        return chatModel.stream(new Prompt(springAiMessages, options))
                .map(response -> response.getResult().getOutput().getContent());
    }

    public List<Double> embed(String text) {
        return embeddingModel.embed(text);
    }

    private List<Message> convertMessages(List<AiMessage> messages) {
        return messages.stream().map(m -> switch (m.getRole().toLowerCase()) {
            case "system" -> new SystemMessage(m.getContent());
            case "user" -> new UserMessage(m.getContent());
            case "assistant" -> new AssistantMessage(m.getContent());
            default -> new UserMessage(m.getContent());
        }).collect(Collectors.toList());
    }

    @Data
    public static class AiMessage {
        private String role;
        private String content;
    }
}
