package com.app.sqlvisualizer_core_api.domain.history.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QueryHistoryPageResponse {
    private List<QueryHistoryResponse> items;
    private int page;
    private int size;
    
    @JsonProperty("totalItems")
    private long totalItems;
    
    @JsonProperty("totalPages")
    private int totalPages;
}
