package com.aquafarm.intel.controller;
import com.aquafarm.intel.domain.ProductionForecast; import com.aquafarm.intel.repo.ProductionForecastRepository;
import org.springframework.web.bind.annotation.*; import java.util.*; import java.util.UUID;
@RestController @RequestMapping("/api/forecasts")
public class ForecastController {
  private final ProductionForecastRepository repo; public ForecastController(ProductionForecastRepository repo){this.repo=repo;}
  @GetMapping public List<ProductionForecast> all(@RequestParam UUID batchId){ return repo.findByBatchIdOrderByPredictedAtDesc(batchId); }
}
