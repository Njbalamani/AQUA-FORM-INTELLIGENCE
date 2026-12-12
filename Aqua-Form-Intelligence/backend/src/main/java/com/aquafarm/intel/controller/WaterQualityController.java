package com.aquafarm.intel.controller;
import com.aquafarm.intel.domain.*; import com.aquafarm.intel.repo.*; import com.aquafarm.intel.service.WaterQualityService;
import org.springframework.web.bind.annotation.*; import java.time.Instant; import java.util.*;

@RestController @RequestMapping("/api/water-quality")
public class WaterQualityController {
  private final WaterQualitySensorRepository sensors; private final WaterQualityReadingRepository readings; private final WaterQualityAlertRepository alerts;
  private final AquacultureFarmRepository farms; private final PondRepository ponds; private final TankRepository tanks; private final WaterQualityService service;
  public WaterQualityController(WaterQualitySensorRepository sensors, WaterQualityReadingRepository readings, WaterQualityAlertRepository alerts, AquacultureFarmRepository farms, PondRepository ponds, TankRepository tanks, WaterQualityService service){
    this.sensors=sensors; this.readings=readings; this.alerts=alerts; this.farms=farms; this.ponds=ponds; this.tanks=tanks; this.service=service; }

  @GetMapping("/sensors") public List<WaterQualitySensor> sensors(@RequestParam(required=false) UUID farmId){ return farmId==null?sensors.findAll():sensors.findByFarmId(farmId); }
  @PostMapping("/sensors") public Map<String,Object> register(@RequestBody Map<String,Object> body){
    WaterQualitySensor s=new WaterQualitySensor(); s.setFarm(farms.findById(UUID.fromString((String)body.get("farmId"))).orElseThrow());
    if(body.get("pondId")!=null) s.setPond(ponds.findById(UUID.fromString((String)body.get("pondId"))).orElseThrow());
    if(body.get("tankId")!=null) s.setTank(tanks.findById(UUID.fromString((String)body.get("tankId"))).orElseThrow());
    s.setDeviceId((String)body.get("deviceId")); s.setSensorType((String)body.getOrDefault("sensorType","MULTI")); s.setUnit((String)body.get("unit")); s.setSimulated(Boolean.TRUE.equals(body.get("simulated")));
    String token = UUID.randomUUID().toString().replace("-","");
    s.setAuthTokenHash(Integer.toHexString(token.hashCode())); // demo hash; replace with strong hash in prod
    sensors.save(s);
    Map<String,Object> resp=new HashMap<>(); resp.put("sensor", s); resp.put("deviceToken", token); resp.put("note","Store token securely; shown once.");
    return resp;
  }

  @GetMapping("/readings") public List<WaterQualityReading> readings(@RequestParam(required=false) UUID pondId, @RequestParam(required=false) UUID sensorId){
    if(sensorId!=null) return readings.findTop100BySensorIdOrderByRecordedAtDesc(sensorId);
    if(pondId!=null) return readings.findTop100ByPondIdOrderByRecordedAtDesc(pondId);
    return readings.findAll().stream().sorted((a,b)->b.getRecordedAt().compareTo(a.getRecordedAt())).limit(100).toList();
  }

  @PostMapping("/readings") public WaterQualityReading ingest(@RequestBody Map<String,Object> body){
    String deviceId = (String) body.get("deviceId");
    WaterQualitySensor sensor = sensors.findByDeviceId(deviceId).orElseThrow(() -> new NoSuchElementException("Unknown sensor"));
    String token = (String) body.get("deviceToken");
    if (sensor.getAuthTokenHash()!=null && token!=null && !sensor.getAuthTokenHash().equals(Integer.toHexString(token.hashCode()))) throw new SecurityException("Invalid device token");
    WaterQualityReading r=new WaterQualityReading(); r.setSensor(sensor); r.setPond(sensor.getPond()); r.setTank(sensor.getTank());
    r.setMetric(((String)body.get("metric")).toLowerCase()); r.setValue(((Number)body.get("value")).doubleValue()); r.setUnit((String)body.get("unit"));
    r.setRecordedAt(body.get("recordedAt")!=null?Instant.parse((String)body.get("recordedAt")):Instant.now());
    r.setSource((String)body.getOrDefault("source","API")); r.setSimulated(Boolean.TRUE.equals(body.get("simulated")));
    return service.ingest(r);
  }

  @GetMapping("/alerts") public List<WaterQualityAlert> alerts(@RequestParam(required=false) UUID farmId){
    return farmId==null?alerts.findAll().stream().sorted((a,b)->b.getCreatedAt().compareTo(a.getCreatedAt())).toList():alerts.findByFarmIdOrderByCreatedAtDesc(farmId);
  }
  @PostMapping("/alerts/{id}/ack") public WaterQualityAlert ack(@PathVariable UUID id){ WaterQualityAlert a=alerts.findById(id).orElseThrow(); a.setStatus(AlertStatus.ACKNOWLEDGED); return alerts.save(a); }
  @PostMapping("/alerts/{id}/resolve") public WaterQualityAlert resolve(@PathVariable UUID id){ WaterQualityAlert a=alerts.findById(id).orElseThrow(); a.setStatus(AlertStatus.RESOLVED); a.setResolvedAt(Instant.now()); return alerts.save(a); }
}
