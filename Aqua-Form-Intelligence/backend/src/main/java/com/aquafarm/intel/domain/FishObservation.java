package com.aquafarm.intel.domain;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;
@Entity @Table(name="fish_observations")
public class FishObservation {
    @Id @GeneratedValue private UUID id;
    @ManyToOne(optional=false) @JoinColumn(name="batch_id") private StockingBatch batch;
    @Column(name="observed_at", nullable=false) private Instant observedAt = Instant.now();
    @Column(name="observer_name") private String observerName;
    @Column(name="behavior_notes", columnDefinition="text") private String behaviorNotes;
    @Column(name="mortality_count") private Integer mortalityCount = 0;
    @Column(name="health_status", nullable=false) private String healthStatus = "NORMAL";
    @Column(name="image_path") private String imagePath;
    public UUID getId(){return id;} public void setId(UUID id){this.id=id;}
    public StockingBatch getBatch(){return batch;} public void setBatch(StockingBatch v){this.batch=v;}
    public Instant getObservedAt(){return observedAt;} public void setObservedAt(Instant v){this.observedAt=v;}
    public String getObserverName(){return observerName;} public void setObserverName(String v){this.observerName=v;}
    public String getBehaviorNotes(){return behaviorNotes;} public void setBehaviorNotes(String v){this.behaviorNotes=v;}
    public Integer getMortalityCount(){return mortalityCount;} public void setMortalityCount(Integer v){this.mortalityCount=v;}
    public String getHealthStatus(){return healthStatus;} public void setHealthStatus(String v){this.healthStatus=v;}
    public String getImagePath(){return imagePath;} public void setImagePath(String v){this.imagePath=v;}
}
