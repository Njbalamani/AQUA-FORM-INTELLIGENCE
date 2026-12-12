package com.aquafarm.intel.repo;
import com.aquafarm.intel.domain.ProductionForecast;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;
public interface ProductionForecastRepository extends JpaRepository<ProductionForecast, UUID> {
    java.util.List<ProductionForecast> findByBatchIdOrderByPredictedAtDesc(UUID batchId);
}
