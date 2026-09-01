package com.app.sqlvisualizer_core_api.domain.ai.dto;

import lombok.Data;

@Data
public class SpeechRequest {
    private String text;
    private String locale;
    private String model;
    private String voice;
}
