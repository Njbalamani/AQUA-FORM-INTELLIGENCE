package com.aquafarm.intel.controller;
import com.aquafarm.intel.repo.*; import com.aquafarm.intel.domain.*; import org.springframework.web.bind.annotation.*; import java.util.*; import java.time.*;
@RestController @RequestMapping("/api/dashboard")
public class DashboardController {
  private final AquacultureFarmRepository farms; private final PondRepository ponds; private final TankRepository tanks; private final StockingBatchRepository batches;
  private final WaterQualityAlertRepository alerts; private final WaterQualitySensorRepository sensors; private final EquipmentRepository equipment; private final FeedInventoryRepository inventory;
  private final HarvestRecordRepository harvests; private final FeedConsumptionRepository consumption;
  public DashboardController(AquacultureFarmRepository farms, PondRepository ponds, TankRepository tanks, StockingBatchRepository batches, WaterQualityAlertRepository alerts, WaterQualitySensorRepository sensors, EquipmentRepository equipment, FeedInventoryRepository inventory, HarvestRecordRepository harvests, FeedConsumptionRepository consumption){
    this.farms=farms; this.ponds=ponds; this.tanks=tanks; this.batches=batches; this.alerts=alerts; this.sensors=sensors; this.equipment=equipment; this.inventory=inventory; this.harvests=harvests; this.consumption=consumption; }
  @GetMapping("/summary")
  public Map<String,Object> summary(@RequestParam(required=false) UUID farmId){
    Map<String,Object> m=new LinkedHashMap<>();
    m.put("farms", farms.count());
    m.put("ponds", farmId==null?ponds.count():ponds.findByFarmId(farmId).size());
    m.put("tanks", farmId==null?tanks.count():tanks.findByFarmId(farmId).size());
    var batchList = farmId==null?batches.findAll():batches.findByFarmId(farmId);
    m.put("activeBatches", batchList.stream().filter(b->b.getStatus()==BatchStatus.ACTIVE).count());
    var alertList = farmId==null?alerts.findAll():alerts.findByFarmIdOrderByCreatedAtDesc(farmId);
    m.put("openAlerts", alertList.stream().filter(a->a.getStatus()==AlertStatus.OPEN).count());
    var sensorList = farmId==null?sensors.findAll():sensors.findByFarmId(farmId);
    long offline=0; Instant cutoff=Instant.now().minusSeconds(300);
    for(var s: sensorList){ if(s.getLastSeenAt()==null || s.getLastSeenAt().isBefore(cutoff)) offline++; }
    m.put("sensors", sensorList.size()); m.put("offlineSensors", offline);
    var eq = farmId==null?equipment.findAll():equipment.findByFarmId(farmId);
    m.put("equipment", eq.size()); m.put("equipmentAttention", eq.stream().filter(e->!"OPERATIONAL".equalsIgnoreCase(e.getStatus())).count());
    var inv = farmId==null?inventory.findAll():inventory.findByFarmId(farmId);
    m.put("lowFeedItems", inv.stream().filter(i->i.getQuantityKg()!=null && i.getReorderLevelKg()!=null && i.getQuantityKg()<=i.getReorderLevelKg()).count());
    // economics snapshot
    double revenue = harvests.findAll().stream().mapToDouble(h->h.getRevenueAmount()==null?0:h.getRevenueAmount()).sum();
    double feedCost = 0.0;
    for (var c: consumption.findAll()) { if(c.getInventory()!=null && c.getInventory().getUnitCostPerKg()!=null) feedCost += c.getQuantityKg()*c.getInventory().getUnitCostPerKg(); }
    m.put("totalRevenue", revenue); m.put("estimatedFeedCost", feedCost); m.put("estimatedMargin", revenue-feedCost);
    m.put("generatedAt", Instant.now().toString());
    return m;
  }
}
