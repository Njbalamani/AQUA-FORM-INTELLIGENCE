package com.aquafarm.intel.domain;
import jakarta.persistence.*;
@Entity @Table(name="tanks")
public class Tank extends BaseEntity {
    @ManyToOne(optional=false) @JoinColumn(name="farm_id") private AquacultureFarm farm;
    @Column(nullable=false) private String name;
    @Column(name="capacity_liters") private Double capacityLiters;
    @Column(name="tank_type") private String tankType;
    @Column(nullable=false) private String status = "ACTIVE";
    public AquacultureFarm getFarm(){return farm;} public void setFarm(AquacultureFarm farm){this.farm=farm;}
    public String getName(){return name;} public void setName(String name){this.name=name;}
    public Double getCapacityLiters(){return capacityLiters;} public void setCapacityLiters(Double capacityLiters){this.capacityLiters=capacityLiters;}
    public String getTankType(){return tankType;} public void setTankType(String tankType){this.tankType=tankType;}
    public String getStatus(){return status;} public void setStatus(String status){this.status=status;}
}
