package com.app.sqlvisualizer_core_api.domain.history.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QueryHistoryRequest {
    private String sql;
    private String dialect;
    private Integer tableCount;
    private Integer joinCount;
    private String complexityLevel;
}
