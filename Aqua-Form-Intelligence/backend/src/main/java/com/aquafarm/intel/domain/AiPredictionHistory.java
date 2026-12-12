package com.aquafarm.intel.domain;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;
@Entity @Table(name="ai_prediction_history")
public class AiPredictionHistory {
    @Id @GeneratedValue private UUID id;
    @Column(name="farm_id") private UUID farmId;
    @Column(name="batch_id") private UUID batchId;
    @Column(name="pond_id") private UUID pondId;
    @Column(name="prediction_type", nullable=false) private String predictionType;
    @Column(name="model_version") private String modelVersion;
    @Column(name="input_summary", columnDefinition="text") private String inputSummary;
    @Column(name="output_summary", columnDefinition="text") private String outputSummary;
    private Double confidence;
    @Column(name="created_at", nullable=false) private Instant createdAt = Instant.now();
    public UUID getId(){return id;} public void setId(UUID id){this.id=id;}
    public UUID getFarmId(){return farmId;} public void setFarmId(UUID v){this.farmId=v;}
    public UUID getBatchId(){return batchId;} public void setBatchId(UUID v){this.batchId=v;}
    public UUID getPondId(){return pondId;} public void setPondId(UUID v){this.pondId=v;}
    public String getPredictionType(){return predictionType;} public void setPredictionType(String v){this.predictionType=v;}
    public String getModelVersion(){return modelVersion;} public void setModelVersion(String v){this.modelVersion=v;}
    public String getInputSummary(){return inputSummary;} public void setInputSummary(String v){this.inputSummary=v;}
    public String getOutputSummary(){return outputSummary;} public void setOutputSummary(String v){this.outputSummary=v;}
    public Double getConfidence(){return confidence;} public void setConfidence(Double v){this.confidence=v;}
    public Instant getCreatedAt(){return createdAt;} public void setCreatedAt(Instant v){this.createdAt=v;}
}
