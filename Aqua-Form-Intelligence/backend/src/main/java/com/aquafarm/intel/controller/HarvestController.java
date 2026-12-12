package com.aquafarm.intel.controller;
import com.aquafarm.intel.domain.*; import com.aquafarm.intel.repo.*; import org.springframework.web.bind.annotation.*; import java.util.*; import java.util.UUID;
@RestController @RequestMapping("/api/harvests")
public class HarvestController {
  private final HarvestRecordRepository repo; private final StockingBatchRepository batches;
  public HarvestController(HarvestRecordRepository repo, StockingBatchRepository batches){this.repo=repo; this.batches=batches;}
  @GetMapping public List<HarvestRecord> all(@RequestParam UUID batchId){ return repo.findByBatchIdOrderByHarvestedAtDesc(batchId); }
  @PostMapping public HarvestRecord create(@RequestBody HarvestRecord h){ h.setBatch(batches.findById(h.getBatch().getId()).orElseThrow()); return repo.save(h); }
}
