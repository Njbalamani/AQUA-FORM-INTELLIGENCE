package com.aquafarm.intel.repo;
import com.aquafarm.intel.domain.Tank;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;
public interface TankRepository extends JpaRepository<Tank, UUID> {
    java.util.List<Tank> findByFarmId(UUID farmId);
}
