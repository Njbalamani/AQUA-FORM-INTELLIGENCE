package com.aquafarm.intel.controller;
import com.aquafarm.intel.domain.*; import com.aquafarm.intel.repo.*; import org.springframework.web.bind.annotation.*; import java.util.*; import java.util.UUID;
@RestController @RequestMapping("/api/tanks")
public class TankController {
  private final TankRepository repo; private final AquacultureFarmRepository farms;
  public TankController(TankRepository repo, AquacultureFarmRepository farms){this.repo=repo; this.farms=farms;}
  @GetMapping public List<Tank> all(@RequestParam(required=false) UUID farmId){ return farmId==null?repo.findAll():repo.findByFarmId(farmId); }
  @PostMapping public Tank create(@RequestBody Tank t){ if(t.getFarm()!=null&&t.getFarm().getId()!=null) t.setFarm(farms.findById(t.getFarm().getId()).orElseThrow()); return repo.save(t); }
  @PutMapping("/{id}") public Tank update(@PathVariable UUID id, @RequestBody Tank t){ t.setId(id); if(t.getFarm()!=null&&t.getFarm().getId()!=null) t.setFarm(farms.findById(t.getFarm().getId()).orElseThrow()); return repo.save(t); }
  @DeleteMapping("/{id}") public void delete(@PathVariable UUID id){ repo.deleteById(id); }
}
