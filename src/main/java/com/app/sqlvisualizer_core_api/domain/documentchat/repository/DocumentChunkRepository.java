package com.app.sqlvisualizer_core_api.domain.documentchat.repository;

import com.app.sqlvisualizer_core_api.domain.documentchat.entity.DocumentChunk;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface DocumentChunkRepository extends JpaRepository<DocumentChunk, String> {
    interface Match {
        String getId();
        String getSourceFile();
        String getContent();
    }

    @Query(value = "SELECT id, source_file AS \"sourceFile\", content FROM document_chunks "
            + "WHERE embedding IS NOT NULL AND embedding <=> CAST(:embedding AS vector) <= :maxDistance "
            + "ORDER BY embedding <=> CAST(:embedding AS vector), id", nativeQuery = true)
    List<Match> findRelevant(@Param("embedding") String embedding, @Param("maxDistance") double maxDistance, Pageable pageable);
}
