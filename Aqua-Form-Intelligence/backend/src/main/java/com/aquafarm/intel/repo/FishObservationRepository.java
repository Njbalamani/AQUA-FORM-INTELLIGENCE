package com.aquafarm.intel.repo;
import com.aquafarm.intel.domain.FishObservation;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;
public interface FishObservationRepository extends JpaRepository<FishObservation, UUID> {
    java.util.List<FishObservation> findByBatchIdOrderByObservedAtDesc(UUID batchId);
}
