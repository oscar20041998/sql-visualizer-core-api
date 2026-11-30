package com.app.sqlvisualizer_core_api.domain.history.service;

import org.springframework.ai.embedding.EmbeddingModel;

import java.util.List;

public class QueryHistoryEmbeddingClient {

    public static final String MODEL_ID = "text-embedding-3-large";

    private final EmbeddingModel embeddingModel;

    public QueryHistoryEmbeddingClient(EmbeddingModel embeddingModel) {
        this.embeddingModel = embeddingModel;
    }

    public double[] embed(String text) {
        List<Double> values = embeddingModel.embed(text);
        return values.stream().mapToDouble(Double::doubleValue).toArray();
    }
}
