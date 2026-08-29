package com.app.sqlvisualizer_core_api.domain.analysis.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SqlMetricsDTO {
    private int windowFunctions;
    private int groupBy;
    private int orderBy;
    private int distinct;
    private int having;
    private int where;
    private int subqueryDepth;
    private int subqueryCount;
    private int conditionCount;
    private int operationAndFunctionCount;
    private int lineCount;
    private int joinCount;
    private int cteCount;
    private int tableCount;
    private int selectFields;
    private int finalSelectFieldCount;
}
