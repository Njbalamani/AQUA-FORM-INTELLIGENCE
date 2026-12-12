package com.aquafarm.intel.domain;
import jakarta.persistence.*;
import java.time.LocalDate;
@Entity @Table(name="stocking_batches")
public class StockingBatch extends BaseEntity {
    @ManyToOne(optional=false) @JoinColumn(name="farm_id") private AquacultureFarm farm;
    @ManyToOne @JoinColumn(name="pond_id") private Pond pond;
    @ManyToOne @JoinColumn(name="tank_id") private Tank tank;
    @ManyToOne(optional=false) @JoinColumn(name="species_id") private Species species;
    @Column(name="batch_code", nullable=false, unique=true) private String batchCode;
    @Column(nullable=false) private Integer quantity;
    @Column(name="stocked_at", nullable=false) private LocalDate stockedAt;
    @Column(name="expected_harvest_at") private LocalDate expectedHarvestAt;
    @Enumerated(EnumType.STRING) @Column(nullable=false) private BatchStatus status = BatchStatus.ACTIVE;
    @Column(name="initial_avg_weight_g") private Double initialAvgWeightG;
    @Column(columnDefinition="text") private String notes;
    public AquacultureFarm getFarm(){return farm;} public void setFarm(AquacultureFarm v){this.farm=v;}
    public Pond getPond(){return pond;} public void setPond(Pond v){this.pond=v;}
    public Tank getTank(){return tank;} public void setTank(Tank v){this.tank=v;}
    public Species getSpecies(){return species;} public void setSpecies(Species v){this.species=v;}
    public String getBatchCode(){return batchCode;} public void setBatchCode(String v){this.batchCode=v;}
    public Integer getQuantity(){return quantity;} public void setQuantity(Integer v){this.quantity=v;}
    public LocalDate getStockedAt(){return stockedAt;} public void setStockedAt(LocalDate v){this.stockedAt=v;}
    public LocalDate getExpectedHarvestAt(){return expectedHarvestAt;} public void setExpectedHarvestAt(LocalDate v){this.expectedHarvestAt=v;}
    public BatchStatus getStatus(){return status;} public void setStatus(BatchStatus v){this.status=v;}
    public Double getInitialAvgWeightG(){return initialAvgWeightG;} public void setInitialAvgWeightG(Double v){this.initialAvgWeightG=v;}
    public String getNotes(){return notes;} public void setNotes(String v){this.notes=v;}
}
