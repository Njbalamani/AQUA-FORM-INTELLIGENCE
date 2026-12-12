package com.aquafarm.intel.controller;
import com.aquafarm.intel.domain.*; import com.aquafarm.intel.repo.*; import org.springframework.web.bind.annotation.*; import java.util.*; import java.util.UUID;
@RestController @RequestMapping("/api/ponds")
public class PondController {
  private final PondRepository repo; private final AquacultureFarmRepository farms;
  public PondController(PondRepository repo, AquacultureFarmRepository farms){this.repo=repo; this.farms=farms;}
  @GetMapping public List<Pond> all(@RequestParam(required=false) UUID farmId){ return farmId==null?repo.findAll():repo.findByFarmId(farmId); }
  @PostMapping public Pond create(@RequestBody Pond p){ if(p.getFarm()!=null && p.getFarm().getId()!=null) p.setFarm(farms.findById(p.getFarm().getId()).orElseThrow()); return repo.save(p); }
  @PutMapping("/{id}") public Pond update(@PathVariable UUID id, @RequestBody Pond p){ p.setId(id); if(p.getFarm()!=null && p.getFarm().getId()!=null) p.setFarm(farms.findById(p.getFarm().getId()).orElseThrow()); return repo.save(p); }
  @DeleteMapping("/{id}") public void delete(@PathVariable UUID id){ repo.deleteById(id); }
}
