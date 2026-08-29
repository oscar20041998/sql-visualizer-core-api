package com.app.sqlvisualizer_core_api.domain.analysis.controller;

import com.app.sqlvisualizer_core_api.domain.analysis.dto.AnalysisResultDTO;
import com.app.sqlvisualizer_core_api.domain.analysis.service.CalciteAnalyzerService;
import com.app.sqlvisualizer_core_api.domain.user.entity.User;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.apache.calcite.sql.parser.SqlParseException;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/analysis")
@RequiredArgsConstructor
public class SqlAnalysisController {

    private final CalciteAnalyzerService analyzerService;

    @PostMapping("/analyze")
    public ResponseEntity<AnalysisResultDTO> analyze(
            @AuthenticationPrincipal User user,
            @RequestBody AnalysisRequest request
    ) throws SqlParseException {
        return ResponseEntity.ok(analyzerService.analyze(request.getSql(), request.getDialect(), user));
    }

    @Data
    public static class AnalysisRequest {
        private String sql;
        private String dialect;
        private String locale;
    }
}
