package com.aquafarm.intel.repo;
import com.aquafarm.intel.domain.StockingBatch;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;
public interface StockingBatchRepository extends JpaRepository<StockingBatch, UUID> {
    java.util.List<StockingBatch> findByFarmId(UUID farmId); java.util.List<StockingBatch> findByPondId(UUID pondId);
}
