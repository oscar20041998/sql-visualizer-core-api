package com.app.sqlvisualizer_core_api.domain.analysis.service;

import com.app.sqlvisualizer_core_api.domain.analysis.dto.AnalysisResultDTO;
import com.app.sqlvisualizer_core_api.domain.user.entity.User;
import org.apache.calcite.sql.parser.SqlParseException;

public interface CalciteAnalyzerService {

    AnalysisResultDTO analyze(String sql, String dialect, User user) throws SqlParseException;
}
