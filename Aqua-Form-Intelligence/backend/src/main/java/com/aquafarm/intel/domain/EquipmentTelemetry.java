package com.aquafarm.intel.domain;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;
@Entity @Table(name="equipment_telemetry")
public class EquipmentTelemetry {
    @Id @GeneratedValue private UUID id;
    @ManyToOne(optional=false) @JoinColumn(name="equipment_id") private Equipment equipment;
    @Column(name="recorded_at", nullable=false) private Instant recordedAt = Instant.now();
    @Column(nullable=false) private String metric;
    @Column(nullable=false) private Double value;
    private String unit;
    @Column(nullable=false) private boolean simulated = false;
    public UUID getId(){return id;} public void setId(UUID id){this.id=id;}
    public Equipment getEquipment(){return equipment;} public void setEquipment(Equipment v){this.equipment=v;}
    public Instant getRecordedAt(){return recordedAt;} public void setRecordedAt(Instant v){this.recordedAt=v;}
    public String getMetric(){return metric;} public void setMetric(String v){this.metric=v;}
    public Double getValue(){return value;} public void setValue(Double v){this.value=v;}
    public String getUnit(){return unit;} public void setUnit(String v){this.unit=v;}
    public boolean isSimulated(){return simulated;} public void setSimulated(boolean v){this.simulated=v;}
}
