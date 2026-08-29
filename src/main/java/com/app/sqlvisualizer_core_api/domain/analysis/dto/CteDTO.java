package com.app.sqlvisualizer_core_api.domain.analysis.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CteDTO {
    private String id;
    private String name;
    private String body;
    private List<String> tables;
    private List<String> fields;
    private Integer usageCount;
    private List<String> dependencies;
    private Boolean isRecursive;
    private String estimatedComplexity;
    private Boolean isUnused;
    private List<String> columnReferences;
    private Integer lineCount;
}
