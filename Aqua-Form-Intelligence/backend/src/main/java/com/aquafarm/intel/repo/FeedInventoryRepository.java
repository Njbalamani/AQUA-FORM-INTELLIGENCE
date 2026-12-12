package com.aquafarm.intel.repo;
import com.aquafarm.intel.domain.FeedInventory;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;
public interface FeedInventoryRepository extends JpaRepository<FeedInventory, UUID> {
    java.util.List<FeedInventory> findByFarmId(UUID farmId);
}
