package com.aquafarm.intel.repo;
import com.aquafarm.intel.domain.HarvestRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;
public interface HarvestRecordRepository extends JpaRepository<HarvestRecord, UUID> {
    java.util.List<HarvestRecord> findByBatchIdOrderByHarvestedAtDesc(UUID batchId);
}
