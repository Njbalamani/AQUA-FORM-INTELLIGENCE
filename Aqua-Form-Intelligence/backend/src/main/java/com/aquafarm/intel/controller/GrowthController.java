package com.aquafarm.intel.controller;
import com.aquafarm.intel.domain.*; import com.aquafarm.intel.repo.*; import org.springframework.web.bind.annotation.*; import java.util.*; import java.util.UUID;
@RestController @RequestMapping("/api/growth")
public class GrowthController {
  private final GrowthMeasurementRepository repo; private final StockingBatchRepository batches;
  public GrowthController(GrowthMeasurementRepository repo, StockingBatchRepository batches){this.repo=repo; this.batches=batches;}
  @GetMapping public List<GrowthMeasurement> all(@RequestParam UUID batchId){ return repo.findByBatchIdOrderByMeasuredAtAsc(batchId); }
  @PostMapping public GrowthMeasurement create(@RequestBody GrowthMeasurement m){ m.setBatch(batches.findById(m.getBatch().getId()).orElseThrow()); return repo.save(m); }
}
