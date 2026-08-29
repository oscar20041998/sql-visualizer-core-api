package com.app.sqlvisualizer_core_api.domain.analysis.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QueryFieldDTO {
    private String field;
    private String alias;
    private String origin;
    private String sourceTable;
    private String type;
}
