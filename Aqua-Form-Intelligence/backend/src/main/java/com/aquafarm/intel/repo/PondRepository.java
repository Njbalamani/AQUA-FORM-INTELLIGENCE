package com.aquafarm.intel.repo;
import com.aquafarm.intel.domain.Pond;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;
public interface PondRepository extends JpaRepository<Pond, UUID> {
    java.util.List<Pond> findByFarmId(UUID farmId);
}
