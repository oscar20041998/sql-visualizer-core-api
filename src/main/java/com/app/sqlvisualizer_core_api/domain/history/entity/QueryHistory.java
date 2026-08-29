package com.app.sqlvisualizer_core_api.domain.history.entity;

import com.app.sqlvisualizer_core_api.domain.user.entity.User;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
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

    // pgvector embedding. For JPA, we might need a custom Type or use native queries.
    // For now, representing it as float[] and we will handle it in the repository.
    @Column(name = "embedding", columnDefinition = "vector(1536)")
    private float[] embedding;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
