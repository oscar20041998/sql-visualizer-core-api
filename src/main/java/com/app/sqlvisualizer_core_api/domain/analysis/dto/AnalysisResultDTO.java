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
public class AnalysisResultDTO {
    private String rawSql;
    private String dialect;
    private boolean hasCTE;
    private List<TableNodeDTO> tables;
    private List<JoinEdgeDTO> joins;
    private List<CteDTO> ctes;
    private SqlMetricsDTO metrics;
    private ComplexityScoreDTO complexity;
    private ExecutionCostDTO executionCost;
    private List<QueryFieldDTO> mainQueryFields;
    private Object structuralReport; // Using Object for now or specific DTO
}
