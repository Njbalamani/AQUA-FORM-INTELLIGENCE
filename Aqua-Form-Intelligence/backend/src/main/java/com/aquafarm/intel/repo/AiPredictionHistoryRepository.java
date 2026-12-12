package com.aquafarm.intel.repo;
import com.aquafarm.intel.domain.AiPredictionHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;
public interface AiPredictionHistoryRepository extends JpaRepository<AiPredictionHistory, UUID> {
    java.util.List<AiPredictionHistory> findTop100ByOrderByCreatedAtDesc();
}
