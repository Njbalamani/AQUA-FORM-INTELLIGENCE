package com.aquafarm.intel.controller;
import com.aquafarm.intel.domain.*; import com.aquafarm.intel.repo.*; import org.springframework.web.bind.annotation.*; import java.time.Instant; import java.util.*; import java.util.UUID;
@RestController @RequestMapping("/api/feeding")
public class FeedingController {
  private final FeedingScheduleRepository schedules; private final FeedInventoryRepository inventory; private final FeedConsumptionRepository consumption;
  private final StockingBatchRepository batches; private final AquacultureFarmRepository farms;
  public FeedingController(FeedingScheduleRepository schedules, FeedInventoryRepository inventory, FeedConsumptionRepository consumption, StockingBatchRepository batches, AquacultureFarmRepository farms){
    this.schedules=schedules; this.inventory=inventory; this.consumption=consumption; this.batches=batches; this.farms=farms; }
  @GetMapping("/schedules") public List<FeedingSchedule> sched(@RequestParam UUID batchId){ return schedules.findByBatchId(batchId); }
  @PostMapping("/schedules") public FeedingSchedule addSched(@RequestBody FeedingSchedule s){ s.setBatch(batches.findById(s.getBatch().getId()).orElseThrow()); return schedules.save(s); }
  @GetMapping("/inventory") public List<FeedInventory> inv(@RequestParam UUID farmId){ return inventory.findByFarmId(farmId); }
  @PostMapping("/inventory") public FeedInventory addInv(@RequestBody FeedInventory f){ f.setFarm(farms.findById(f.getFarm().getId()).orElseThrow()); f.setUpdatedAt(Instant.now()); return inventory.save(f); }
  @PutMapping("/inventory/{id}") public FeedInventory updInv(@PathVariable UUID id, @RequestBody FeedInventory f){ FeedInventory ex=inventory.findById(id).orElseThrow(); ex.setFeedName(f.getFeedName()); ex.setFeedType(f.getFeedType()); ex.setQuantityKg(f.getQuantityKg()); ex.setReorderLevelKg(f.getReorderLevelKg()); ex.setUnitCostPerKg(f.getUnitCostPerKg()); ex.setUpdatedAt(Instant.now()); return inventory.save(ex); }
  @GetMapping("/consumption") public List<FeedConsumption> cons(@RequestParam UUID batchId){ return consumption.findByBatchIdOrderByFedAtDesc(batchId); }
  @PostMapping("/consumption") public FeedConsumption addCons(@RequestBody FeedConsumption c){ c.setBatch(batches.findById(c.getBatch().getId()).orElseThrow()); if(c.getInventory()!=null && c.getInventory().getId()!=null){ FeedInventory inv=inventory.findById(c.getInventory().getId()).orElseThrow(); inv.setQuantityKg(Math.max(0, inv.getQuantityKg() - c.getQuantityKg())); inv.setUpdatedAt(Instant.now()); inventory.save(inv); c.setInventory(inv);} else c.setInventory(null); return consumption.save(c); }
}
