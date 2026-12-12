package com.aquafarm.intel.repo;
import com.aquafarm.intel.domain.AquacultureFarm;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;
public interface AquacultureFarmRepository extends JpaRepository<AquacultureFarm, UUID> {
    
}
