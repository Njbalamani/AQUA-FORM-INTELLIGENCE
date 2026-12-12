package com.aquafarm.intel.repo;
import com.aquafarm.intel.domain.FeedingSchedule;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;
public interface FeedingScheduleRepository extends JpaRepository<FeedingSchedule, UUID> {
    java.util.List<FeedingSchedule> findByBatchId(UUID batchId);
}
