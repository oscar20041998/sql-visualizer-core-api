package com.app.sqlvisualizer_core_api.domain.analysis.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JoinEdgeDTO {
    private String id;
    private String source;
    private String target;
    private String joinType;
    private String condition;
}
