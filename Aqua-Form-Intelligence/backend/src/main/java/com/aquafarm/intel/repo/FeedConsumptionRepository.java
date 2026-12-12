package com.aquafarm.intel.repo;
import com.aquafarm.intel.domain.FeedConsumption;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;
public interface FeedConsumptionRepository extends JpaRepository<FeedConsumption, UUID> {
    java.util.List<FeedConsumption> findByBatchIdOrderByFedAtDesc(UUID batchId);
}
