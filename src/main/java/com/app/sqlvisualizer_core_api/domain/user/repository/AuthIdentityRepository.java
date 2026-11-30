package com.app.sqlvisualizer_core_api.domain.user.repository;

import com.app.sqlvisualizer_core_api.domain.user.entity.AuthIdentity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AuthIdentityRepository extends JpaRepository<AuthIdentity, UUID> {
    Optional<AuthIdentity> findByIssuerAndSubject(String issuer, String subject);

    @Query("select distinct identity.provider from AuthIdentity identity " +
            "where identity.user.id = :userId order by identity.provider")
    List<String> findLinkedProvidersByUserId(@Param("userId") UUID userId);
}
