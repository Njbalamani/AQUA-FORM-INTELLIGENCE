package com.aquafarm.intel.repo;
import com.aquafarm.intel.domain.EquipmentTelemetry;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;
public interface EquipmentTelemetryRepository extends JpaRepository<EquipmentTelemetry, UUID> {
    java.util.List<EquipmentTelemetry> findTop100ByEquipmentIdOrderByRecordedAtDesc(UUID equipmentId);
}
