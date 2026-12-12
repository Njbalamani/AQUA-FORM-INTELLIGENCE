package com.aquafarm.intel.repo;
import com.aquafarm.intel.domain.WaterQualityReading;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;
public interface WaterQualityReadingRepository extends JpaRepository<WaterQualityReading, UUID> {
    java.util.List<WaterQualityReading> findTop100ByPondIdOrderByRecordedAtDesc(UUID pondId); java.util.List<WaterQualityReading> findTop100BySensorIdOrderByRecordedAtDesc(UUID sensorId); java.util.List<WaterQualityReading> findByPondIdAndRecordedAtAfterOrderByRecordedAtAsc(UUID pondId, java.time.Instant after);
}
