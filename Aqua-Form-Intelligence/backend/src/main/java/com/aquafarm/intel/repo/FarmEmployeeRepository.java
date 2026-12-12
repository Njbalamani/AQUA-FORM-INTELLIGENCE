package com.aquafarm.intel.repo;
import com.aquafarm.intel.domain.FarmEmployee;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;
public interface FarmEmployeeRepository extends JpaRepository<FarmEmployee, UUID> {
    java.util.List<FarmEmployee> findByFarmId(UUID farmId);
}
