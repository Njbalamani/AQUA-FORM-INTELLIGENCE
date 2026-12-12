package com.aquafarm.intel.repo;
import com.aquafarm.intel.domain.GrowthMeasurement;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;
public interface GrowthMeasurementRepository extends JpaRepository<GrowthMeasurement, UUID> {
    java.util.List<GrowthMeasurement> findByBatchIdOrderByMeasuredAtAsc(UUID batchId);
}
