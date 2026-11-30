package com.app.sqlvisualizer_core_api.domain.ai.service;

public interface SpeechService {

    byte[] generateSpeech(String text, String locale, String model, String voice);
}
