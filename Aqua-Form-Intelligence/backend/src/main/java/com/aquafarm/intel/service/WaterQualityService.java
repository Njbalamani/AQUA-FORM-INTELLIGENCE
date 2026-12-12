package com.aquafarm.intel.service;
import com.aquafarm.intel.domain.*; import com.aquafarm.intel.repo.*; import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.Transactional;
import java.time.Instant; import java.util.*;

@Service
public class WaterQualityService {
  private final WaterQualityReadingRepository readings; private final WaterQualityAlertRepository alerts; private final WaterQualitySensorRepository sensors; private final AuditService audit;
  public WaterQualityService(WaterQualityReadingRepository readings, WaterQualityAlertRepository alerts, WaterQualitySensorRepository sensors, AuditService audit){ this.readings=readings; this.alerts=alerts; this.sensors=sensors; this.audit=audit; }

  @Transactional
  public WaterQualityReading ingest(WaterQualityReading r){
    WaterQualityReading saved = readings.save(r);
    WaterQualitySensor s = saved.getSensor(); s.setLastSeenAt(Instant.now()); sensors.save(s);
    evaluateAlert(saved);
    return saved;
  }

  private void evaluateAlert(WaterQualityReading r){
    String m = r.getMetric(); double v = r.getValue();
    Double min=null,max=null; String label=m;
    switch(m){
      case "temperature" -> {min=20.0; max=33.0; label="Temperature";}
      case "ph" -> {min=6.5; max=8.5; label="pH";}
      case "dissolved_oxygen","do" -> {min=4.0; max=null; label="Dissolved oxygen";}
      case "salinity" -> {min=0.0; max=35.0; label="Salinity";}
      case "turbidity" -> {min=0.0; max=50.0; label="Turbidity";}
      case "ammonia" -> {min=0.0; max=0.5; label="Ammonia";}
      default -> { return; }
    }
    boolean bad = (min!=null && v<min) || (max!=null && v>max);
    if(!bad) return;
    WaterQualityAlert a=new WaterQualityAlert(); a.setFarm(r.getSensor().getFarm()); a.setPond(r.getPond()); a.setTank(r.getTank()); a.setSensor(r.getSensor());
    a.setMetric(m); a.setReadingValue(v); a.setThresholdInfo("expected " + (min==null?"-":min) + " to " + (max==null?"-":max));
    double severityScore = 0;
    if(min!=null && v<min) severityScore = (min-v)/Math.max(1e-6, Math.abs(min));
    if(max!=null && v>max) severityScore = Math.max(severityScore,(v-max)/Math.max(1e-6, Math.abs(max)));
    a.setSeverity(severityScore>0.5?AlertSeverity.CRITICAL:severityScore>0.25?AlertSeverity.HIGH:severityScore>0.1?AlertSeverity.MEDIUM:AlertSeverity.LOW);
    a.setMessage(label+" out of safe range: "+v+". Potential deterioration risk; verify sensor and inspect pond. (Not a confirmed diagnosis.)");
    a.setSimulated(r.isSimulated());
    alerts.save(a); audit.log("WQ_ALERT","WaterQualityAlert",a.getId().toString(),a.getMessage());
  }
}
