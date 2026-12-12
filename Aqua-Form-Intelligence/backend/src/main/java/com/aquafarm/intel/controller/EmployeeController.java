package com.aquafarm.intel.controller;
import com.aquafarm.intel.domain.*; import com.aquafarm.intel.repo.*; import org.springframework.web.bind.annotation.*; import java.util.*; import java.util.UUID;
@RestController @RequestMapping("/api/employees")
public class EmployeeController {
  private final FarmEmployeeRepository repo; private final AquacultureFarmRepository farms;
  public EmployeeController(FarmEmployeeRepository repo, AquacultureFarmRepository farms){this.repo=repo; this.farms=farms;}
  @GetMapping public List<FarmEmployee> all(@RequestParam(required=false) UUID farmId){ return farmId==null?repo.findAll():repo.findByFarmId(farmId); }
  @PostMapping public FarmEmployee create(@RequestBody FarmEmployee e){ e.setFarm(farms.findById(e.getFarm().getId()).orElseThrow()); return repo.save(e); }
  @PutMapping("/{id}") public FarmEmployee update(@PathVariable UUID id, @RequestBody FarmEmployee e){ FarmEmployee ex=repo.findById(id).orElseThrow(); ex.setFullName(e.getFullName()); ex.setEmail(e.getEmail()); ex.setRoleTitle(e.getRoleTitle()); ex.setPhone(e.getPhone()); ex.setActive(e.isActive()); return repo.save(ex); }
  @DeleteMapping("/{id}") public void delete(@PathVariable UUID id){ repo.deleteById(id); }
}
