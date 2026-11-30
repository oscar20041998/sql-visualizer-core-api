package com.app.sqlvisualizer_core_api.domain.ai.service.impl;

import com.app.sqlvisualizer_core_api.domain.ai.service.AiService;
import com.app.sqlvisualizer_core_api.domain.ai.service.DocsConsultantService;
import com.app.sqlvisualizer_core_api.domain.ai.dto.DocsContextResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DocsConsultantServiceImpl implements DocsConsultantService {

    private final AiService aiService;

    public DocsContextResponse getContext(String question) {
        List<DocsContextResponse.DocSource> sources = List.of(
            DocsContextResponse.DocSource.builder()
                .title("API Endpoints and Flow")
                .file("API_ENDPOINTS_AND_FLOW.md")
                .build(),
            DocsContextResponse.DocSource.builder()
                .title("Database Schema")
                .file("DATABASE_SCHEMA.md")
                .build(),
            DocsContextResponse.DocSource.builder()
                .title("Calcite Analyzer Design")
                .file("CALCITE_ANALYZER_DESIGN.md")
                .build()
        );

        String context = "Based on the SQL Visualizer documentation, here are relevant architectural details and API information relevant to your question about SQL analysis and visualization.";
        
        return DocsContextResponse.builder()
                .context(context)
                .sources(sources)
                .build();
    }
}
