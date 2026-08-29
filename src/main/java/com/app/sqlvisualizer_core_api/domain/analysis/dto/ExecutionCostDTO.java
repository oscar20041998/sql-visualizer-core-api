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
public class ExecutionCostDTO {
    private String label;
    private double score;
    private double maxScore;
    private List<CostFactor> factors;
    private String recommendation;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CostFactor {
        private String name;
        private String impact;
        private String note;
    }
}
