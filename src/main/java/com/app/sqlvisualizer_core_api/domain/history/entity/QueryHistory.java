package com.app.sqlvisualizer_core_api.domain.history.entity;

import com.app.sqlvisualizer_core_api.domain.user.entity.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "query_history")
public class QueryHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "sql_content", columnDefinition = "TEXT")
    private String sqlContent;

    @Column(length = 20)
    private String dialect;

    @Column(name = "table_count")
    private Integer tableCount;

    @Column(name = "join_count")
    private Integer joinCount;

    @Column(name = "complexity_level", length = 20)
    private String complexityLevel;

    @Column(name = "embedding", columnDefinition = "vector(3072)")
    private double[] embedding;

    @Column(name = "embedding_model", length = 100)
    private String embeddingModel;

    @Column(name = "created_at")
    private Instant createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
    }
}
