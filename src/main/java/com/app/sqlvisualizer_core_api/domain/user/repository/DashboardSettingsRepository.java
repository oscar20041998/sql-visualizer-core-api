package com.app.sqlvisualizer_core_api.domain.user.repository;

import com.app.sqlvisualizer_core_api.domain.user.entity.DashboardSettings;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface DashboardSettingsRepository extends JpaRepository<DashboardSettings, UUID> {
    Optional<DashboardSettings> findByUserId(UUID userId);
}
