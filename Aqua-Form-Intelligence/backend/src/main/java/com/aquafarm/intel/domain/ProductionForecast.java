package com.aquafarm.intel.domain;
import jakarta.persistence.*;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;
@Entity @Table(name="production_forecasts")
public class ProductionForecast {
    @Id @GeneratedValue private UUID id;
    @ManyToOne(optional=false) @JoinColumn(name="batch_id") private StockingBatch batch;
    @Column(name="forecast_type", nullable=false) private String forecastType;
    @Column(name="predicted_at", nullable=false) private Instant predictedAt = Instant.now();
    @Column(name="target_date") private LocalDate targetDate;
    @Column(name="predicted_value") private Double predictedValue;
    private Double confidence;
    @Column(name="model_version") private String modelVersion;
    @Column(columnDefinition="text") private String details;
    public UUID getId(){return id;} public void setId(UUID id){this.id=id;}
    public StockingBatch getBatch(){return batch;} public void setBatch(StockingBatch v){this.batch=v;}
    public String getForecastType(){return forecastType;} public void setForecastType(String v){this.forecastType=v;}
    public Instant getPredictedAt(){return predictedAt;} public void setPredictedAt(Instant v){this.predictedAt=v;}
    public LocalDate getTargetDate(){return targetDate;} public void setTargetDate(LocalDate v){this.targetDate=v;}
    public Double getPredictedValue(){return predictedValue;} public void setPredictedValue(Double v){this.predictedValue=v;}
    public Double getConfidence(){return confidence;} public void setConfidence(Double v){this.confidence=v;}
    public String getModelVersion(){return modelVersion;} public void setModelVersion(String v){this.modelVersion=v;}
    public String getDetails(){return details;} public void setDetails(String v){this.details=v;}
}
