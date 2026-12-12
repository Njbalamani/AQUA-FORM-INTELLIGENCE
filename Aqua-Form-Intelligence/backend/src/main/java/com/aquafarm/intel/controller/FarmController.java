package com.aquafarm.intel.controller;
import com.aquafarm.intel.domain.*; import com.aquafarm.intel.repo.*; import com.aquafarm.intel.service.AuditService;
import org.springframework.web.bind.annotation.*; import java.util.*; import java.util.UUID;
@RestController @RequestMapping("/api/farms")
public class FarmController {
  private final AquacultureFarmRepository repo; private final AuditService audit;
  public FarmController(AquacultureFarmRepository repo, AuditService audit){this.repo=repo; this.audit=audit;}
  @GetMapping public List<AquacultureFarm> all(){ return repo.findAll(); }
  @PostMapping public AquacultureFarm create(@RequestBody AquacultureFarm f){ var s=repo.save(f); audit.log("CREATE","Farm",s.getId().toString(),"Created farm"); return s; }
  @GetMapping("/{id}") public AquacultureFarm one(@PathVariable UUID id){ return repo.findById(id).orElseThrow(); }
  @PutMapping("/{id}") public AquacultureFarm update(@PathVariable UUID id, @RequestBody AquacultureFarm f){ f.setId(id); return repo.save(f); }
  @DeleteMapping("/{id}") public void delete(@PathVariable UUID id){ repo.deleteById(id); }
}
