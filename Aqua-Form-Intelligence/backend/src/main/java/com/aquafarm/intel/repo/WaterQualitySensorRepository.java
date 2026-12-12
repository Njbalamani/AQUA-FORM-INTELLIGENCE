package com.aquafarm.intel.repo;
import com.aquafarm.intel.domain.WaterQualitySensor;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface WaterQualitySensorRepository extends JpaRepository<WaterQualitySensor, UUID> {
    Optional<WaterQualitySensor> findByDeviceId(String deviceId);
    List<WaterQualitySensor> findByFarmId(UUID farmId);
    List<WaterQualitySensor> findByPondId(UUID pondId);
}
