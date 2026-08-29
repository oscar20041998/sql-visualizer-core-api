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
}
