package com.app.sqlvisualizer_core_api.domain.documentchat.entity;

import jakarta.persistence.*;
import lombok.Getter;

@Entity
@Table(name = "document_chunks")
@Getter
public class DocumentChunk {
    @Id
    private String id;
}
