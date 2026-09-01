package com.app.sqlvisualizer_core_api.domain.history.controller;

import com.app.sqlvisualizer_core_api.domain.history.dto.QueryHistoryPageResponse;
import com.app.sqlvisualizer_core_api.domain.history.dto.QueryHistoryRequest;
import com.app.sqlvisualizer_core_api.domain.history.dto.QueryHistoryResponse;
import com.app.sqlvisualizer_core_api.domain.history.dto.UpdateEmbeddingRequest;
import com.app.sqlvisualizer_core_api.domain.history.service.QueryHistoryService;
import com.app.sqlvisualizer_core_api.domain.user.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/history")
@RequiredArgsConstructor
public class QueryHistoryController {

    private final QueryHistoryService historyService;

    @PostMapping
    public ResponseEntity<QueryHistoryResponse> saveHistory(
            @AuthenticationPrincipal User user,
            @RequestBody QueryHistoryRequest request
    ) {
        QueryHistoryResponse response = historyService.saveHistory(user, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<QueryHistoryPageResponse> getHistory(
            @AuthenticationPrincipal User user,
            @RequestParam(required = false) String query,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "50") int size
    ) {
        QueryHistoryPageResponse response = historyService.searchHistory(user, query, page, size);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{id}/embedding")
    public ResponseEntity<QueryHistoryResponse> updateEmbedding(
            @AuthenticationPrincipal User user,
            @PathVariable UUID id,
            @RequestBody UpdateEmbeddingRequest request
    ) {
        QueryHistoryResponse response = historyService.updateEmbedding(user, id, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteHistory(
            @AuthenticationPrincipal User user,
            @PathVariable UUID id
    ) {
        historyService.deleteHistory(user, id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping
    public ResponseEntity<Void> clearHistory(
            @AuthenticationPrincipal User user
    ) {
        historyService.clearAllHistory(user);
        return ResponseEntity.noContent().build();
    }
}
