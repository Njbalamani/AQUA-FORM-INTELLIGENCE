package com.aquafarm.intel.controller;
import com.aquafarm.intel.domain.*; import com.aquafarm.intel.repo.*; import org.springframework.web.bind.annotation.*; import java.time.Instant; import java.util.*; import java.util.UUID;
@RestController @RequestMapping("/api/equipment")
public class EquipmentController {
  private final EquipmentRepository repo; private final EquipmentTelemetryRepository tel; private final AquacultureFarmRepository farms; private final PondRepository ponds; private final TankRepository tanks;
  public EquipmentController(EquipmentRepository repo, EquipmentTelemetryRepository tel, AquacultureFarmRepository farms, PondRepository ponds, TankRepository tanks){this.repo=repo; this.tel=tel; this.farms=farms; this.ponds=ponds; this.tanks=tanks;}
  @GetMapping public List<Equipment> all(@RequestParam(required=false) UUID farmId){ return farmId==null?repo.findAll():repo.findByFarmId(farmId); }
  @PostMapping public Equipment create(@RequestBody Equipment e){ e.setFarm(farms.findById(e.getFarm().getId()).orElseThrow()); if(e.getPond()!=null&&e.getPond().getId()!=null) e.setPond(ponds.findById(e.getPond().getId()).orElseThrow()); else e.setPond(null); if(e.getTank()!=null&&e.getTank().getId()!=null) e.setTank(tanks.findById(e.getTank().getId()).orElseThrow()); else e.setTank(null); return repo.save(e); }
  @PutMapping("/{id}") public Equipment update(@PathVariable UUID id, @RequestBody Equipment e){ Equipment ex=repo.findById(id).orElseThrow(); ex.setName(e.getName()); ex.setEquipmentType(e.getEquipmentType()); ex.setStatus(e.getStatus()); ex.setLastMaintenanceAt(e.getLastMaintenanceAt()); ex.setNextMaintenanceAt(e.getNextMaintenanceAt()); ex.setNotes(e.getNotes()); return repo.save(ex); }
  @GetMapping("/{id}/telemetry") public List<EquipmentTelemetry> telemetry(@PathVariable UUID id){ return tel.findTop100ByEquipmentIdOrderByRecordedAtDesc(id); }
  @PostMapping("/{id}/telemetry") public EquipmentTelemetry addTelemetry(@PathVariable UUID id, @RequestBody EquipmentTelemetry t){ t.setEquipment(repo.findById(id).orElseThrow()); if(t.getRecordedAt()==null) t.setRecordedAt(Instant.now()); return tel.save(t); }
}
