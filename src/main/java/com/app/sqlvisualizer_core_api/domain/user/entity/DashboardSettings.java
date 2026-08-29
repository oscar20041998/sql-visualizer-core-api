package com.app.sqlvisualizer_core_api.domain.user.entity;

import jakarta.persistence.*;
import lombok.*;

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

    @Column(name = "default_dialect", length = 20)
    private String defaultDialect;

    @Column(length = 10)
    private String language;

    @Column(name = "auto_analyze")
    private Boolean autoAnalyze;

    @Column(name = "graph_layout_algorithm", length = 50)
    private String graphLayoutAlgorithm;

    @Column(name = "graph_node_spacing", length = 20)
    private String graphNodeSpacing;

    @Column(name = "graph_edge_style", length = 20)
    private String graphEdgeStyle;

    @Column(name = "accent_color", length = 20)
    private String accentColor;

    @Column(name = "ai_provider", length = 50)
    private String aiProvider;

    @Column(name = "ai_model_id", length = 100)
    private String aiModelId;

    @Column(name = "ai_temperature")
    private Double aiTemperature;

    @Column(name = "ai_system_prompt", columnDefinition = "TEXT")
    private String aiSystemPrompt;
}
