package com.app.sqlvisualizer_core_api.domain.ai.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DocsContextResponse {
    private String context;
    private List<DocSource> sources;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DocSource {
        private String title;
        private String file;
    }
}
