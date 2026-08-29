package com.app.sqlvisualizer_core_api.domain.history.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QueryHistoryResponse {
    private UUID id;
    private String sql;
    private String dialect;
    private Integer tableCount;
    private Integer joinCount;
    private String complexityLevel;
    private LocalDateTime createdAt;
}
