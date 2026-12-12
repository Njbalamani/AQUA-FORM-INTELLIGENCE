package com.aquafarm.intel.domain;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;
@Entity @Table(name="water_quality_readings")
public class WaterQualityReading {
    @Id @GeneratedValue private UUID id;
    @ManyToOne(optional=false) @JoinColumn(name="sensor_id") private WaterQualitySensor sensor;
    @ManyToOne @JoinColumn(name="pond_id") private Pond pond;
    @ManyToOne @JoinColumn(name="tank_id") private Tank tank;
    @Column(nullable=false) private String metric;
    @Column(nullable=false) private Double value;
    private String unit;
    @Column(name="recorded_at", nullable=false) private Instant recordedAt;
    @Column(nullable=false) private String source = "MQTT";
    @Column(nullable=false) private boolean simulated = false;
    @Column(name="created_at", nullable=false) private Instant createdAt = Instant.now();
    public UUID getId(){return id;} public void setId(UUID id){this.id=id;}
    public WaterQualitySensor getSensor(){return sensor;} public void setSensor(WaterQualitySensor v){this.sensor=v;}
    public Pond getPond(){return pond;} public void setPond(Pond v){this.pond=v;}
    public Tank getTank(){return tank;} public void setTank(Tank v){this.tank=v;}
    public String getMetric(){return metric;} public void setMetric(String v){this.metric=v;}
    public Double getValue(){return value;} public void setValue(Double v){this.value=v;}
    public String getUnit(){return unit;} public void setUnit(String v){this.unit=v;}
    public Instant getRecordedAt(){return recordedAt;} public void setRecordedAt(Instant v){this.recordedAt=v;}
    public String getSource(){return source;} public void setSource(String v){this.source=v;}
    public boolean isSimulated(){return simulated;} public void setSimulated(boolean v){this.simulated=v;}
    public Instant getCreatedAt(){return createdAt;} public void setCreatedAt(Instant v){this.createdAt=v;}
}
