package com.app.sqlvisualizer_core_api.domain.history.controller;

import com.app.sqlvisualizer_core_api.domain.history.dto.QueryHistoryRequest;
import com.app.sqlvisualizer_core_api.domain.history.dto.QueryHistoryResponse;
import com.app.sqlvisualizer_core_api.domain.history.service.QueryHistoryService;
import com.app.sqlvisualizer_core_api.domain.user.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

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
        return ResponseEntity.status(HttpStatus.CREATED).body(historyService.saveHistory(user, request));
    }

    @GetMapping
    public ResponseEntity<List<QueryHistoryResponse>> getHistory(
            @AuthenticationPrincipal User user,
            @RequestParam(required = false) String query,
            @RequestParam(defaultValue = "50") int limit
    ) {
        return ResponseEntity.ok(historyService.searchHistory(user, query, limit));
    }
}
