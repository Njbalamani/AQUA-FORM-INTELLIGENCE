package com.aquafarm.intel.repo;
import com.aquafarm.intel.domain.TreatmentRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;
public interface TreatmentRecordRepository extends JpaRepository<TreatmentRecord, UUID> {
    java.util.List<TreatmentRecord> findByBatchIdOrderByTreatedAtDesc(UUID batchId);
}
