package com.aquafarm.intel.repo;
import com.aquafarm.intel.domain.Species;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;
public interface SpeciesRepository extends JpaRepository<Species, UUID> {
    
}
