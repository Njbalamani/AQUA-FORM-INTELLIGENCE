package com.aquafarm.intel.domain;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;
@Entity @Table(name="feed_consumption")
public class FeedConsumption {
    @Id @GeneratedValue private UUID id;
    @ManyToOne(optional=false) @JoinColumn(name="batch_id") private StockingBatch batch;
    @ManyToOne @JoinColumn(name="inventory_id") private FeedInventory inventory;
    @Column(name="fed_at", nullable=false) private Instant fedAt = Instant.now();
    @Column(name="quantity_kg", nullable=false) private Double quantityKg;
    @Column(columnDefinition="text") private String notes;
    public UUID getId(){return id;} public void setId(UUID id){this.id=id;}
    public StockingBatch getBatch(){return batch;} public void setBatch(StockingBatch v){this.batch=v;}
    public FeedInventory getInventory(){return inventory;} public void setInventory(FeedInventory v){this.inventory=v;}
    public Instant getFedAt(){return fedAt;} public void setFedAt(Instant v){this.fedAt=v;}
    public Double getQuantityKg(){return quantityKg;} public void setQuantityKg(Double v){this.quantityKg=v;}
    public String getNotes(){return notes;} public void setNotes(String v){this.notes=v;}
}
