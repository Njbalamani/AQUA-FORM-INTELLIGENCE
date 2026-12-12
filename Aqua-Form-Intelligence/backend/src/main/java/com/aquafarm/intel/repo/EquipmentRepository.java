package com.aquafarm.intel.repo;
import com.aquafarm.intel.domain.Equipment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;
public interface EquipmentRepository extends JpaRepository<Equipment, UUID> {
    java.util.List<Equipment> findByFarmId(UUID farmId);
}
