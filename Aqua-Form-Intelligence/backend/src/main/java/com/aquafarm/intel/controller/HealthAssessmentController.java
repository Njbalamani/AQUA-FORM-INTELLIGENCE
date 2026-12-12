package com.aquafarm.intel.controller;
import com.aquafarm.intel.domain.*; import com.aquafarm.intel.repo.*; import org.springframework.web.bind.annotation.*; import java.util.*; import java.util.UUID;
@RestController @RequestMapping("/api/health-assessments")
public class HealthAssessmentController {
  private final HealthAssessmentRepository repo; private final StockingBatchRepository batches; private final FishObservationRepository obs;
  public HealthAssessmentController(HealthAssessmentRepository repo, StockingBatchRepository batches, FishObservationRepository obs){this.repo=repo; this.batches=batches; this.obs=obs;}
  @GetMapping public List<HealthAssessment> all(@RequestParam UUID batchId){ return repo.findByBatchIdOrderByAssessedAtDesc(batchId); }
  @PostMapping public HealthAssessment create(@RequestBody HealthAssessment h){ h.setBatch(batches.findById(h.getBatch().getId()).orElseThrow()); if(h.getObservation()!=null && h.getObservation().getId()!=null) h.setObservation(obs.findById(h.getObservation().getId()).orElseThrow()); else h.setObservation(null); h.setAiGenerated(false); if(h.getReviewStatus()==null) h.setReviewStatus("PENDING_REVIEW"); return repo.save(h); }
  @PostMapping("/{id}/review") public HealthAssessment review(@PathVariable UUID id, @RequestBody Map<String,String> body){ HealthAssessment h=repo.findById(id).orElseThrow(); h.setReviewStatus(body.getOrDefault("reviewStatus","REVIEWED")); h.setReviewedBy(body.get("reviewedBy")); if(body.get("recommendation")!=null) h.setRecommendation(body.get("recommendation")); return repo.save(h); }
}
