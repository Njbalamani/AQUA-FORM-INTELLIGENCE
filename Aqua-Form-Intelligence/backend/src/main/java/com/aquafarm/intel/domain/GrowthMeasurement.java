package com.aquafarm.intel.domain;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.UUID;
@Entity @Table(name="growth_measurements")
public class GrowthMeasurement {
    @Id @GeneratedValue private UUID id;
    @ManyToOne(optional=false) @JoinColumn(name="batch_id") private StockingBatch batch;
    @Column(name="measured_at", nullable=false) private LocalDate measuredAt;
    @Column(name="sample_size") private Integer sampleSize;
    @Column(name="avg_weight_g", nullable=false) private Double avgWeightG;
    @Column(name="avg_length_cm") private Double avgLengthCm;
    @Column(name="biomass_kg") private Double biomassKg;
    @Column(columnDefinition="text") private String notes;
    public UUID getId(){return id;} public void setId(UUID id){this.id=id;}
    public StockingBatch getBatch(){return batch;} public void setBatch(StockingBatch v){this.batch=v;}
    public LocalDate getMeasuredAt(){return measuredAt;} public void setMeasuredAt(LocalDate v){this.measuredAt=v;}
    public Integer getSampleSize(){return sampleSize;} public void setSampleSize(Integer v){this.sampleSize=v;}
    public Double getAvgWeightG(){return avgWeightG;} public void setAvgWeightG(Double v){this.avgWeightG=v;}
    public Double getAvgLengthCm(){return avgLengthCm;} public void setAvgLengthCm(Double v){this.avgLengthCm=v;}
    public Double getBiomassKg(){return biomassKg;} public void setBiomassKg(Double v){this.biomassKg=v;}
    public String getNotes(){return notes;} public void setNotes(String v){this.notes=v;}
}
