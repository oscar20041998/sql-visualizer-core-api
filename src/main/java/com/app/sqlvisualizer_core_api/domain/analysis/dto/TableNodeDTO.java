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
public class TableNodeDTO {
    private String id;
    private String name;
    private String alias;
    private List<String> columns;
    private Boolean isSubquery;
    private Boolean isCTE;
}
