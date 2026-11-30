package com.app.sqlvisualizer_core_api.domain.analysis.service.impl;

import com.app.sqlvisualizer_core_api.domain.analysis.dto.AnalysisResultDTO;
import com.app.sqlvisualizer_core_api.domain.analysis.parser.DialectSqlParser;
import com.app.sqlvisualizer_core_api.domain.analysis.parser.SqlAnalysisVisitor;
import com.app.sqlvisualizer_core_api.domain.analysis.service.CalciteAnalyzerService;
import com.app.sqlvisualizer_core_api.domain.history.dto.QueryHistoryRequest;
import com.app.sqlvisualizer_core_api.domain.history.service.QueryHistoryService;
import com.app.sqlvisualizer_core_api.domain.scoring.service.ComplexityScoringEngine;
import com.app.sqlvisualizer_core_api.domain.user.entity.User;
import lombok.RequiredArgsConstructor;
import org.apache.calcite.sql.SqlNode;
import org.apache.calcite.sql.parser.SqlParseException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CalciteAnalyzerServiceImpl implements CalciteAnalyzerService {

    private final DialectSqlParser parser;
    private final ComplexityScoringEngine scoringEngine;
    private final QueryHistoryService historyService;

    public AnalysisResultDTO analyze(String sql, String dialect, User user) throws SqlParseException {
        SqlNode node = parser.parse(sql, dialect);
        SqlAnalysisVisitor visitor = new SqlAnalysisVisitor();
        node.accept(visitor);

        AnalysisResultDTO result = AnalysisResultDTO.builder()
                .rawSql(sql)
                .dialect(dialect)
                .hasCTE(!visitor.getCtes().isEmpty())
                .tables(visitor.getTables())
                .joins(visitor.getJoins())
                .ctes(visitor.getCtes())
                .metrics(visitor.getMetrics())
                .complexity(scoringEngine.calculateScore(visitor.getMetrics()))
                .mainQueryFields(visitor.getMainQueryFields())
                .build();

        // Automatic Trigger: Save to history
        historyService.saveHistory(user, QueryHistoryRequest.builder()
                .sql(sql)
                .dialect(dialect)
                .tableCount(visitor.getMetrics().getTableCount())
                .joinCount(visitor.getMetrics().getJoinCount())
                .complexityLevel(result.getComplexity().getLevel())
                .build());

        return result;
    }
}
