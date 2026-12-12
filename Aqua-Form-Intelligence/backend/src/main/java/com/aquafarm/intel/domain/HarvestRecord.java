package com.aquafarm.intel.domain;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.UUID;
@Entity @Table(name="harvest_records")
public class HarvestRecord {
    @Id @GeneratedValue private UUID id;
    @ManyToOne(optional=false) @JoinColumn(name="batch_id") private StockingBatch batch;
    @Column(name="harvested_at", nullable=false) private LocalDate harvestedAt;
    @Column(name="total_weight_kg", nullable=false) private Double totalWeightKg;
    @Column(name="total_count") private Integer totalCount;
    @Column(name="revenue_amount") private Double revenueAmount = 0.0;
    @Column(columnDefinition="text") private String notes;
    public UUID getId(){return id;} public void setId(UUID id){this.id=id;}
    public StockingBatch getBatch(){return batch;} public void setBatch(StockingBatch v){this.batch=v;}
    public LocalDate getHarvestedAt(){return harvestedAt;} public void setHarvestedAt(LocalDate v){this.harvestedAt=v;}
    public Double getTotalWeightKg(){return totalWeightKg;} public void setTotalWeightKg(Double v){this.totalWeightKg=v;}
    public Integer getTotalCount(){return totalCount;} public void setTotalCount(Integer v){this.totalCount=v;}
    public Double getRevenueAmount(){return revenueAmount;} public void setRevenueAmount(Double v){this.revenueAmount=v;}
    public String getNotes(){return notes;} public void setNotes(String v){this.notes=v;}
}
