package com.aquafarm.intel.controller;
import com.aquafarm.intel.domain.Species; import com.aquafarm.intel.repo.SpeciesRepository; import org.springframework.web.bind.annotation.*; import java.util.*; import java.util.UUID;
@RestController @RequestMapping("/api/species")
public class SpeciesController {
  private final SpeciesRepository repo; public SpeciesController(SpeciesRepository repo){this.repo=repo;}
  @GetMapping public List<Species> all(){ return repo.findAll(); }
  @PostMapping public Species create(@RequestBody Species s){ return repo.save(s); }
  @PutMapping("/{id}") public Species update(@PathVariable UUID id, @RequestBody Species s){ s.setId(id); return repo.save(s); }
  @DeleteMapping("/{id}") public void delete(@PathVariable UUID id){ repo.deleteById(id); }
}
