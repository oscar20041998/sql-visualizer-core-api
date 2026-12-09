package com.app.sqlvisualizer_core_api.domain.user.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "refresh_token_families")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RefreshTokenFamily {

    @Id
    private UUID id;

    @Column(name = "revoked_at")
    private Instant revokedAt;
}
