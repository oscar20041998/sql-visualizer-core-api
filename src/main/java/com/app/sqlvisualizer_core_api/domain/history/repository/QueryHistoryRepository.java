package com.app.sqlvisualizer_core_api.domain.history.repository;

import com.app.sqlvisualizer_core_api.domain.history.entity.QueryHistory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface QueryHistoryRepository extends JpaRepository<QueryHistory, UUID> {

    @Query("SELECT q.id AS id, q.sqlContent AS sqlContent, q.dialect AS dialect, q.tableCount AS tableCount, "
            + "q.joinCount AS joinCount, q.complexityLevel AS complexityLevel, q.embeddingModel AS embeddingModel, "
            + "q.createdAt AS createdAt FROM QueryHistory q WHERE q.user.id = :userId ORDER BY q.createdAt DESC")
    List<QueryHistorySummary> findSimilarQueriesByEmbedding(
            @Param("userId") UUID userId,
            Pageable pageable
    );

    Page<QueryHistorySummary> findByUserIdOrderByCreatedAtDesc(UUID userId, Pageable pageable);

    long countByUserId(UUID userId);

    boolean existsByIdAndUserId(UUID id, UUID userId);

    Optional<QueryHistorySummary> findSummaryById(UUID id);

    @Modifying
    @Transactional
    @Query("DELETE FROM QueryHistory q WHERE q.user.id = :userId")
    void deleteByUserId(@Param("userId") UUID userId);

    @Modifying
    @Transactional
    @Query("DELETE FROM QueryHistory q WHERE q.user.id = :userId AND q.id = :id")
    int deleteByUserIdAndId(@Param("userId") UUID userId, @Param("id") UUID id);

    @Modifying
    @Transactional
    @Query(value = "UPDATE query_history SET embedding = CAST(:embedding AS vector), embedding_model = :model WHERE id = :id",
            nativeQuery = true)
    int updateEmbedding(@Param("id") UUID id, @Param("embedding") String embedding, @Param("model") String model);
}

