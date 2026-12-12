package com.aquafarm.intel.controller;
import com.aquafarm.intel.domain.*; import com.aquafarm.intel.repo.*; import com.aquafarm.intel.service.AuditService;
import org.springframework.http.MediaType; import org.springframework.web.bind.annotation.*; import org.springframework.web.multipart.MultipartFile;
import java.io.*; import java.nio.file.*; import java.util.*; import java.util.UUID;
@RestController @RequestMapping("/api/observations")
public class ObservationController {
  private final FishObservationRepository repo; private final StockingBatchRepository batches; private final AuditService audit;
  public ObservationController(FishObservationRepository repo, StockingBatchRepository batches, AuditService audit){this.repo=repo; this.batches=batches; this.audit=audit;}
  @GetMapping public List<FishObservation> all(@RequestParam UUID batchId){ return repo.findByBatchIdOrderByObservedAtDesc(batchId); }
  @PostMapping public FishObservation create(@RequestBody FishObservation o){ o.setBatch(batches.findById(o.getBatch().getId()).orElseThrow()); return repo.save(o); }
  @PostMapping(value="/{id}/image", consumes=MediaType.MULTIPART_FORM_DATA_VALUE)
  public FishObservation upload(@PathVariable UUID id, @RequestParam("file") MultipartFile file) throws IOException {
    FishObservation o = repo.findById(id).orElseThrow();
    Path dir = Paths.get("data/uploads"); Files.createDirectories(dir);
    String name = id + "-" + file.getOriginalFilename().replaceAll("[^a-zA-Z0-9._-]","_");
    Path dest = dir.resolve(name); Files.copy(file.getInputStream(), dest, StandardCopyOption.REPLACE_EXISTING);
    o.setImagePath(dest.toString()); audit.log("UPLOAD_IMAGE","FishObservation",id.toString(),name); return repo.save(o);
  }
}
