package com.aquafarm.intel.controller;
import com.aquafarm.intel.domain.*; import com.aquafarm.intel.repo.*; import org.springframework.web.bind.annotation.*; import java.util.*; import java.util.UUID;
@RestController @RequestMapping("/api/treatments")
public class TreatmentController {
  private final TreatmentRecordRepository repo; private final StockingBatchRepository batches; private final HealthAssessmentRepository ha;
  public TreatmentController(TreatmentRecordRepository repo, StockingBatchRepository batches, HealthAssessmentRepository ha){this.repo=repo; this.batches=batches; this.ha=ha;}
  @GetMapping public List<TreatmentRecord> all(@RequestParam UUID batchId){ return repo.findByBatchIdOrderByTreatedAtDesc(batchId); }
  @PostMapping public TreatmentRecord create(@RequestBody TreatmentRecord t){ t.setBatch(batches.findById(t.getBatch().getId()).orElseThrow()); if(t.getHealthAssessment()!=null && t.getHealthAssessment().getId()!=null) t.setHealthAssessment(ha.findById(t.getHealthAssessment().getId()).orElseThrow()); else t.setHealthAssessment(null); return repo.save(t); }
}
