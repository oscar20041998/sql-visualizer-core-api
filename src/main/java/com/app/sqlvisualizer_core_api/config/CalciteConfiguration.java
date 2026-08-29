package com.app.sqlvisualizer_core_api.config;

import com.app.sqlvisualizer_core_api.domain.analysis.parser.DialectSqlParser;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CalciteConfiguration {

    @Bean
    public DialectSqlParser dialectSqlParser() {
        return new DialectSqlParser();
    }
}
