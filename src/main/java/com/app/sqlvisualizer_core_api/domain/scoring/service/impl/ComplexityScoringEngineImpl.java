package com.app.sqlvisualizer_core_api.domain.scoring.service.impl;

import com.app.sqlvisualizer_core_api.domain.analysis.dto.ComplexityScoreDTO;
import com.app.sqlvisualizer_core_api.domain.analysis.dto.SqlMetricsDTO;
import com.app.sqlvisualizer_core_api.domain.scoring.service.ComplexityScoringEngine;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class ComplexityScoringEngineImpl implements ComplexityScoringEngine {

    public ComplexityScoreDTO calculateScore(SqlMetricsDTO metrics) {
        List<ComplexityScoreDTO.Factor> factors = new ArrayList<>();

        double joinScore = metrics.getJoinCount() * 4.0;
        factors.add(new ComplexityScoreDTO.Factor("Joins", metrics.getJoinCount(), 4.0, joinScore));

        double selectScore = metrics.getSelectFields() * 0.5;
        factors.add(new ComplexityScoreDTO.Factor("Select Fields", metrics.getSelectFields(), 0.5, selectScore));

        double totalScore = joinScore + selectScore;
        String level = totalScore > 20 ? "HIGH" : totalScore > 10 ? "MEDIUM" : "LOW";

        return ComplexityScoreDTO.builder()
                .level(level)
                .score(totalScore)
                .maxScore(100.0)
                .factors(factors)
                .build();
    }
}
