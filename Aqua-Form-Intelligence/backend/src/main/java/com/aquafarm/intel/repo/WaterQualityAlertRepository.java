package com.aquafarm.intel.repo;
import com.aquafarm.intel.domain.WaterQualityAlert;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;
public interface WaterQualityAlertRepository extends JpaRepository<WaterQualityAlert, UUID> {
    java.util.List<WaterQualityAlert> findByFarmIdOrderByCreatedAtDesc(UUID farmId); java.util.List<WaterQualityAlert> findByStatusOrderByCreatedAtDesc(com.aquafarm.intel.domain.AlertStatus status);
}
