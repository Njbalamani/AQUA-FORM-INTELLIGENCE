package com.aquafarm.intel.domain;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;
@Entity @Table(name="treatment_records")
public class TreatmentRecord {
    @Id @GeneratedValue private UUID id;
    @ManyToOne(optional=false) @JoinColumn(name="batch_id") private StockingBatch batch;
    @ManyToOne @JoinColumn(name="health_assessment_id") private HealthAssessment healthAssessment;
    @Column(name="treated_at", nullable=false) private Instant treatedAt = Instant.now();
    @Column(name="treatment_type", nullable=false) private String treatmentType;
    private String medication; private String dosage;
    @Column(name="administered_by") private String administeredBy;
    @Column(columnDefinition="text") private String notes;
    private String outcome;
    public UUID getId(){return id;} public void setId(UUID id){this.id=id;}
    public StockingBatch getBatch(){return batch;} public void setBatch(StockingBatch v){this.batch=v;}
    public HealthAssessment getHealthAssessment(){return healthAssessment;} public void setHealthAssessment(HealthAssessment v){this.healthAssessment=v;}
    public Instant getTreatedAt(){return treatedAt;} public void setTreatedAt(Instant v){this.treatedAt=v;}
    public String getTreatmentType(){return treatmentType;} public void setTreatmentType(String v){this.treatmentType=v;}
    public String getMedication(){return medication;} public void setMedication(String v){this.medication=v;}
    public String getDosage(){return dosage;} public void setDosage(String v){this.dosage=v;}
    public String getAdministeredBy(){return administeredBy;} public void setAdministeredBy(String v){this.administeredBy=v;}
    public String getNotes(){return notes;} public void setNotes(String v){this.notes=v;}
    public String getOutcome(){return outcome;} public void setOutcome(String v){this.outcome=v;}
}
