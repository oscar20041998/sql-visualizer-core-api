package com.app.sqlvisualizer_core_api.domain.scoring.service;

import com.app.sqlvisualizer_core_api.domain.analysis.dto.ComplexityScoreDTO;
import com.app.sqlvisualizer_core_api.domain.analysis.dto.SqlMetricsDTO;

public interface ComplexityScoringEngine {

    ComplexityScoreDTO calculateScore(SqlMetricsDTO metrics);
}
