package com.aquafarm.intel.controller;
import com.aquafarm.intel.domain.*; import com.aquafarm.intel.repo.*; import com.aquafarm.intel.service.*; import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.web.bind.annotation.*; import org.springframework.web.multipart.MultipartFile;
import java.util.*; import java.time.*; import java.util.UUID;

@RestController @RequestMapping("/api/ai")
public class AiController {
  private final AiClient ai; private final WaterQualityReadingRepository readings; private final GrowthMeasurementRepository growth; private final StockingBatchRepository batches;
  private final AiPredictionHistoryRepository history; private final ProductionForecastRepository forecasts; private final HealthAssessmentRepository health; private final FishObservationRepository obsRepo;
  private final ObjectMapper mapper;
  public AiController(AiClient ai, WaterQualityReadingRepository readings, GrowthMeasurementRepository growth, StockingBatchRepository batches, AiPredictionHistoryRepository history, ProductionForecastRepository forecasts, HealthAssessmentRepository health, FishObservationRepository obsRepo, ObjectMapper mapper){
    this.ai=ai; this.readings=readings; this.growth=growth; this.batches=batches; this.history=history; this.forecasts=forecasts; this.health=health; this.obsRepo=obsRepo; this.mapper=mapper; }

  @PostMapping("/water-quality/anomaly")
  public Map anomaly(@RequestBody Map body){
    UUID pondId = body.get("pondId")==null?null:UUID.fromString(String.valueOf(body.get("pondId")));
    List<WaterQualityReading> data = pondId==null? List.of() : readings.findTop100ByPondIdOrderByRecordedAtDesc(pondId);
    body.put("readings", data.stream().map(r->Map.of("metric",r.getMetric(),"value",r.getValue(),"recordedAt",r.getRecordedAt().toString())).toList());
    Map res = ai.post("/predict/water-quality/anomaly", body); saveHistory(null,null,pondId,"WQ_ANOMALY",res,body); return res;
  }

  @PostMapping("/water-quality/forecast")
  public Map forecast(@RequestBody Map body){
    UUID pondId = body.get("pondId")==null?null:UUID.fromString(String.valueOf(body.get("pondId")));
    String metric = String.valueOf(body.getOrDefault("metric","temperature"));
    List<WaterQualityReading> data = pondId==null? List.of() : readings.findByPondIdAndRecordedAtAfterOrderByRecordedAtAsc(pondId, Instant.now().minus(Duration.ofHours(48)));
    body.put("series", data.stream().filter(r->metric.equalsIgnoreCase(r.getMetric())).map(r->Map.of("ts",r.getRecordedAt().toString(),"value",r.getValue())).toList());
    Map res = ai.post("/predict/water-quality/forecast", body); saveHistory(null,null,pondId,"WQ_FORECAST",res,body); return res;
  }

  @PostMapping("/growth/predict")
  public Map growthPredict(@RequestBody Map body){
    UUID batchId = UUID.fromString(String.valueOf(body.get("batchId")));
    StockingBatch b = batches.findById(batchId).orElseThrow();
    var ms = growth.findByBatchIdOrderByMeasuredAtAsc(batchId);
    body.put("measurements", ms.stream().map(m->Map.of("day", (int)Duration.between(b.getStockedAt().atStartOfDay().toInstant(ZoneOffset.UTC), m.getMeasuredAt().atStartOfDay().toInstant(ZoneOffset.UTC)).toDays(), "avgWeightG", m.getAvgWeightG())).toList());
    body.put("initialAvgWeightG", b.getInitialAvgWeightG());
    Map res = ai.post("/predict/growth", body); saveHistory(b.getFarm().getId(), batchId, b.getPond()!=null?b.getPond().getId():null, "GROWTH", res, body);
    if(res.get("predictedWeightG") instanceof Number n){ ProductionForecast pf=new ProductionForecast(); pf.setBatch(b); pf.setForecastType("GROWTH"); pf.setPredictedValue(n.doubleValue()); pf.setConfidence(res.get("confidence") instanceof Number c?c.doubleValue():null); pf.setModelVersion(String.valueOf(res.get("modelVersion"))); pf.setDetails(String.valueOf(res.get("explanation"))); forecasts.save(pf); }
    return res;
  }

  @PostMapping("/harvest/predict")
  public Map harvestPredict(@RequestBody Map body){
    UUID batchId = UUID.fromString(String.valueOf(body.get("batchId")));
    StockingBatch b = batches.findById(batchId).orElseThrow();
    var ms = growth.findByBatchIdOrderByMeasuredAtAsc(batchId);
    body.put("measurements", ms.stream().map(m->Map.of("day", (int)Duration.between(b.getStockedAt().atStartOfDay().toInstant(ZoneOffset.UTC), m.getMeasuredAt().atStartOfDay().toInstant(ZoneOffset.UTC)).toDays(), "avgWeightG", m.getAvgWeightG())).toList());
    body.put("quantity", b.getQuantity()); body.put("stockedAt", b.getStockedAt().toString()); body.put("targetWeightG", body.getOrDefault("targetWeightG", 500));
    Map res = ai.post("/predict/harvest", body); saveHistory(b.getFarm().getId(), batchId, b.getPond()!=null?b.getPond().getId():null, "HARVEST", res, body);
    if(res.get("predictedHarvestKg") instanceof Number n){ ProductionForecast pf=new ProductionForecast(); pf.setBatch(b); pf.setForecastType("HARVEST"); pf.setPredictedValue(n.doubleValue()); pf.setConfidence(res.get("confidence") instanceof Number c?c.doubleValue():null); pf.setModelVersion(String.valueOf(res.get("modelVersion"))); pf.setDetails(String.valueOf(res.get("explanation"))); if(res.get("estimatedHarvestDate")!=null) pf.setTargetDate(LocalDate.parse(String.valueOf(res.get("estimatedHarvestDate")))); forecasts.save(pf); }
    return res;
  }

  @PostMapping("/feeding/recommend")
  public Map feeding(@RequestBody Map body){ Map res = ai.post("/predict/feeding", body); saveHistory(null, body.get("batchId")!=null?UUID.fromString(String.valueOf(body.get("batchId"))):null, null, "FEEDING", res, body); res.put("note","Recommendation for review by authorized farm personnel. Not an automatic command."); return res; }

  @PostMapping("/equipment/failure-risk")
  public Map equip(@RequestBody Map body){ Map res = ai.post("/predict/equipment-failure", body); saveHistory(null,null,null,"EQUIPMENT_RISK",res,body); return res; }

  @PostMapping(value="/fish-health/classify", consumes={"multipart/form-data"})
  public Map classify(@RequestParam("file") MultipartFile file, @RequestParam("batchId") UUID batchId, @RequestParam(required=false) UUID observationId) throws Exception {
    // forward to AI as base64
    String b64 = Base64.getEncoder().encodeToString(file.getBytes());
    Map res = ai.post("/predict/fish-health-image", Map.of("imageBase64", b64, "filename", file.getOriginalFilename()));
    // store as assessment (PENDING_REVIEW)
    StockingBatch b = batches.findById(batchId).orElseThrow();
    HealthAssessment ha = new HealthAssessment(); ha.setBatch(b); if(observationId!=null) ha.setObservation(obsRepo.findById(observationId).orElse(null));
    ha.setAssessorName("AI-Service"); ha.setLabel(String.valueOf(res.getOrDefault("label","Unknown")));
    ha.setConfidence(res.get("confidence") instanceof Number n?n.doubleValue():null);
    ha.setRiskLevel(String.valueOf(res.getOrDefault("riskLevel","UNKNOWN")));
    ha.setSummary(String.valueOf(res.getOrDefault("summary","AI-assisted visual screening result.")));
    ha.setRecommendation(String.valueOf(res.getOrDefault("recommendation","Review by qualified personnel/veterinarian required. Not a confirmed diagnosis.")));
    ha.setModelVersion(String.valueOf(res.getOrDefault("modelVersion","unknown")));
    ha.setAiGenerated(true); ha.setReviewStatus("PENDING_REVIEW");
    health.save(ha);
    saveHistory(b.getFarm().getId(), batchId, b.getPond()!=null?b.getPond().getId():null, "FISH_HEALTH_IMAGE", res, Map.of("batchId",batchId.toString(),"filename",file.getOriginalFilename()));
    res.put("assessmentId", ha.getId().toString());
    res.put("disclaimer","AI-assisted indicator only. Not a confirmed diagnosis. Veterinary/farm personnel review required.");
    return res;
  }

  @GetMapping("/history") public List<AiPredictionHistory> history(){ return history.findTop100ByOrderByCreatedAtDesc(); }

  private void saveHistory(UUID farmId, UUID batchId, UUID pondId, String type, Map res, Object input){
    try {
      AiPredictionHistory h = new AiPredictionHistory(); h.setFarmId(farmId); h.setBatchId(batchId); h.setPondId(pondId); h.setPredictionType(type);
      h.setModelVersion(res!=null && res.get("modelVersion")!=null?String.valueOf(res.get("modelVersion")):"n/a");
      h.setInputSummary(mapper.writeValueAsString(input)); h.setOutputSummary(mapper.writeValueAsString(res));
      if(res!=null && res.get("confidence") instanceof Number n) h.setConfidence(n.doubleValue());
      history.save(h);
    } catch (Exception ignored) {}
  }
}
