package com.app.sqlvisualizer_core_api.domain.history.dto;

import lombok.Data;

import java.util.List;

@Data
public class UpdateEmbeddingRequest {
    private List<Double> embedding;
    private String embeddingModel;
}
