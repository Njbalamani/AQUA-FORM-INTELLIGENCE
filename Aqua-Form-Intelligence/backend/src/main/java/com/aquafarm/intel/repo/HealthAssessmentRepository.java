package com.aquafarm.intel.repo;
import com.aquafarm.intel.domain.HealthAssessment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;
public interface HealthAssessmentRepository extends JpaRepository<HealthAssessment, UUID> {
    java.util.List<HealthAssessment> findByBatchIdOrderByAssessedAtDesc(UUID batchId);
}
