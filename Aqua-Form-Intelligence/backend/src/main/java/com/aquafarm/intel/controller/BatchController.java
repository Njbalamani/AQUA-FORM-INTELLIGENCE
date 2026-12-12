package com.aquafarm.intel.controller;
import com.aquafarm.intel.domain.*; import com.aquafarm.intel.repo.*; import org.springframework.web.bind.annotation.*; import java.util.*; import java.util.UUID;
@RestController @RequestMapping("/api/batches")
public class BatchController {
  private final StockingBatchRepository repo; private final AquacultureFarmRepository farms; private final PondRepository ponds; private final TankRepository tanks; private final SpeciesRepository species;
  public BatchController(StockingBatchRepository repo, AquacultureFarmRepository farms, PondRepository ponds, TankRepository tanks, SpeciesRepository species){this.repo=repo; this.farms=farms; this.ponds=ponds; this.tanks=tanks; this.species=species;}
  @GetMapping public List<StockingBatch> all(@RequestParam(required=false) UUID farmId){ return farmId==null?repo.findAll():repo.findByFarmId(farmId); }
  @GetMapping("/{id}") public StockingBatch one(@PathVariable UUID id){ return repo.findById(id).orElseThrow(); }
  @PostMapping public StockingBatch create(@RequestBody StockingBatch b){
    if(b.getFarm()!=null&&b.getFarm().getId()!=null) b.setFarm(farms.findById(b.getFarm().getId()).orElseThrow());
    if(b.getPond()!=null&&b.getPond().getId()!=null) b.setPond(ponds.findById(b.getPond().getId()).orElseThrow()); else b.setPond(null);
    if(b.getTank()!=null&&b.getTank().getId()!=null) b.setTank(tanks.findById(b.getTank().getId()).orElseThrow()); else b.setTank(null);
    if(b.getSpecies()!=null&&b.getSpecies().getId()!=null) b.setSpecies(species.findById(b.getSpecies().getId()).orElseThrow());
    return repo.save(b);
  }
  @PutMapping("/{id}") public StockingBatch update(@PathVariable UUID id, @RequestBody StockingBatch b){ b.setId(id); return create(b); }
}
