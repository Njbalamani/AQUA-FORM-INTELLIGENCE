package com.aquafarm.intel.domain;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;
@Entity @Table(name="water_quality_alerts")
public class WaterQualityAlert {
    @Id @GeneratedValue private UUID id;
    @ManyToOne(optional=false) @JoinColumn(name="farm_id") private AquacultureFarm farm;
    @ManyToOne @JoinColumn(name="pond_id") private Pond pond;
    @ManyToOne @JoinColumn(name="tank_id") private Tank tank;
    @ManyToOne @JoinColumn(name="sensor_id") private WaterQualitySensor sensor;
    @Column(nullable=false) private String metric;
    @Enumerated(EnumType.STRING) @Column(nullable=false) private AlertSeverity severity;
    @Column(nullable=false, columnDefinition="text") private String message;
    @Column(name="reading_value") private Double readingValue;
    @Column(name="threshold_info") private String thresholdInfo;
    @Enumerated(EnumType.STRING) @Column(nullable=false) private AlertStatus status = AlertStatus.OPEN;
    @Column(nullable=false) private boolean simulated = false;
    @Column(name="created_at", nullable=false) private Instant createdAt = Instant.now();
    @Column(name="resolved_at") private Instant resolvedAt;
    public UUID getId(){return id;} public void setId(UUID id){this.id=id;}
    public AquacultureFarm getFarm(){return farm;} public void setFarm(AquacultureFarm v){this.farm=v;}
    public Pond getPond(){return pond;} public void setPond(Pond v){this.pond=v;}
    public Tank getTank(){return tank;} public void setTank(Tank v){this.tank=v;}
    public WaterQualitySensor getSensor(){return sensor;} public void setSensor(WaterQualitySensor v){this.sensor=v;}
    public String getMetric(){return metric;} public void setMetric(String v){this.metric=v;}
    public AlertSeverity getSeverity(){return severity;} public void setSeverity(AlertSeverity v){this.severity=v;}
    public String getMessage(){return message;} public void setMessage(String v){this.message=v;}
    public Double getReadingValue(){return readingValue;} public void setReadingValue(Double v){this.readingValue=v;}
    public String getThresholdInfo(){return thresholdInfo;} public void setThresholdInfo(String v){this.thresholdInfo=v;}
    public AlertStatus getStatus(){return status;} public void setStatus(AlertStatus v){this.status=v;}
    public boolean isSimulated(){return simulated;} public void setSimulated(boolean v){this.simulated=v;}
    public Instant getCreatedAt(){return createdAt;} public void setCreatedAt(Instant v){this.createdAt=v;}
    public Instant getResolvedAt(){return resolvedAt;} public void setResolvedAt(Instant v){this.resolvedAt=v;}
}
