package com.aquafarm.intel.domain;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;
@Entity @Table(name="health_assessments")
public class HealthAssessment {
    @Id @GeneratedValue private UUID id;
    @ManyToOne(optional=false) @JoinColumn(name="batch_id") private StockingBatch batch;
    @ManyToOne @JoinColumn(name="observation_id") private FishObservation observation;
    @Column(name="assessed_at", nullable=false) private Instant assessedAt = Instant.now();
    @Column(name="assessor_name") private String assessorName;
    @Column(nullable=false) private String label;
    private Double confidence;
    @Column(name="risk_level") private String riskLevel;
    @Column(columnDefinition="text") private String summary;
    @Column(columnDefinition="text") private String recommendation;
    @Column(name="model_version") private String modelVersion;
    @Column(name="ai_generated", nullable=false) private boolean aiGenerated = false;
    @Column(name="reviewed_by") private String reviewedBy;
    @Column(name="review_status", nullable=false) private String reviewStatus = "PENDING_REVIEW";
    public UUID getId(){return id;} public void setId(UUID id){this.id=id;}
    public StockingBatch getBatch(){return batch;} public void setBatch(StockingBatch v){this.batch=v;}
    public FishObservation getObservation(){return observation;} public void setObservation(FishObservation v){this.observation=v;}
    public Instant getAssessedAt(){return assessedAt;} public void setAssessedAt(Instant v){this.assessedAt=v;}
    public String getAssessorName(){return assessorName;} public void setAssessorName(String v){this.assessorName=v;}
    public String getLabel(){return label;} public void setLabel(String v){this.label=v;}
    public Double getConfidence(){return confidence;} public void setConfidence(Double v){this.confidence=v;}
    public String getRiskLevel(){return riskLevel;} public void setRiskLevel(String v){this.riskLevel=v;}
    public String getSummary(){return summary;} public void setSummary(String v){this.summary=v;}
    public String getRecommendation(){return recommendation;} public void setRecommendation(String v){this.recommendation=v;}
    public String getModelVersion(){return modelVersion;} public void setModelVersion(String v){this.modelVersion=v;}
    public boolean isAiGenerated(){return aiGenerated;} public void setAiGenerated(boolean v){this.aiGenerated=v;}
    public String getReviewedBy(){return reviewedBy;} public void setReviewedBy(String v){this.reviewedBy=v;}
    public String getReviewStatus(){return reviewStatus;} public void setReviewStatus(String v){this.reviewStatus=v;}
}
