package com.aquafarm.intel.domain;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;
@Entity @Table(name="feed_inventory")
public class FeedInventory {
    @Id @GeneratedValue private UUID id;
    @ManyToOne(optional=false) @JoinColumn(name="farm_id") private AquacultureFarm farm;
    @Column(name="feed_name", nullable=false) private String feedName;
    @Column(name="feed_type") private String feedType;
    @Column(name="quantity_kg", nullable=false) private Double quantityKg = 0.0;
    @Column(name="reorder_level_kg") private Double reorderLevelKg = 0.0;
    @Column(name="unit_cost_per_kg") private Double unitCostPerKg = 0.0;
    @Column(name="updated_at", nullable=false) private Instant updatedAt = Instant.now();
    public UUID getId(){return id;} public void setId(UUID id){this.id=id;}
    public AquacultureFarm getFarm(){return farm;} public void setFarm(AquacultureFarm v){this.farm=v;}
    public String getFeedName(){return feedName;} public void setFeedName(String v){this.feedName=v;}
    public String getFeedType(){return feedType;} public void setFeedType(String v){this.feedType=v;}
    public Double getQuantityKg(){return quantityKg;} public void setQuantityKg(Double v){this.quantityKg=v;}
    public Double getReorderLevelKg(){return reorderLevelKg;} public void setReorderLevelKg(Double v){this.reorderLevelKg=v;}
    public Double getUnitCostPerKg(){return unitCostPerKg;} public void setUnitCostPerKg(Double v){this.unitCostPerKg=v;}
    public Instant getUpdatedAt(){return updatedAt;} public void setUpdatedAt(Instant v){this.updatedAt=v;}
}
