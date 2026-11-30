package com.app.sqlvisualizer_core_api.domain.user.entity;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "dashboard_settings")
public class DashboardSettings {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @OneToOne
    @JoinColumn(name = "user_id", unique = true, nullable = false)
    private User user;

    @Column(length = 10)
    private String theme;

    @Column(length = 10)
    private String locale;

    @Column(name = "default_dialect", length = 20)
    private String defaultDialect;

    @Column(name = "auto_analyze")
    private Boolean autoAnalyze;

    @Column(name = "graph_layout", length = 50)
    private String graphLayout;

    @Column(name = "node_spacing", length = 20)
    private String nodeSpacing;

    @Column(name = "edge_style", length = 20)
    private String edgeStyle;

    @Column(name = "accent_color", length = 20)
    private String accentColor;

    @Column(name = "performance_mode")
    private Boolean performanceMode;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "ai_config_json", columnDefinition = "jsonb")
    private JsonNode aiConfigJson;
}
