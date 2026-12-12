package com.aquafarm.intel.controller;
import com.aquafarm.intel.repo.*; import org.springframework.web.bind.annotation.*; import java.util.*; import java.util.UUID;
@RestController @RequestMapping("/api/economics")
public class EconomicsController {
  private final HarvestRecordRepository harvests; private final FeedConsumptionRepository feed; private final FeedInventoryRepository inventory; private final StockingBatchRepository batches;
  public EconomicsController(HarvestRecordRepository harvests, FeedConsumptionRepository feed, FeedInventoryRepository inventory, StockingBatchRepository batches){this.harvests=harvests; this.feed=feed; this.inventory=inventory; this.batches=batches;}
  @GetMapping("/batch/{batchId}")
  public Map<String,Object> batch(@PathVariable UUID batchId){
    var h = harvests.findByBatchIdOrderByHarvestedAtDesc(batchId);
    var c = feed.findByBatchIdOrderByFedAtDesc(batchId);
    double revenue = h.stream().mapToDouble(x->x.getRevenueAmount()==null?0:x.getRevenueAmount()).sum();
    double harvestKg = h.stream().mapToDouble(x->x.getTotalWeightKg()==null?0:x.getTotalWeightKg()).sum();
    double feedKg = c.stream().mapToDouble(x->x.getQuantityKg()==null?0:x.getQuantityKg()).sum();
    double feedCost = c.stream().mapToDouble(x->x.getInventory()!=null && x.getInventory().getUnitCostPerKg()!=null ? x.getQuantityKg()*x.getInventory().getUnitCostPerKg() : 0.0).sum();
    double fcr = (harvestKg>0)? feedKg/harvestKg : 0.0;
    Map<String,Object> m=new LinkedHashMap<>(); m.put("batchId",batchId); m.put("revenue",revenue); m.put("harvestKg",harvestKg); m.put("feedKg",feedKg); m.put("feedCost",feedCost); m.put("margin",revenue-feedCost); m.put("fcr",fcr);
    m.put("note","Cost analysis is partial (feed cost tracked). Add labor/energy/chemicals for full operating cost.");
    return m;
  }
}
