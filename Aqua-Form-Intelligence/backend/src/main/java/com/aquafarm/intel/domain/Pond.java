package com.aquafarm.intel.domain;
import jakarta.persistence.*;
@Entity @Table(name="ponds")
public class Pond extends BaseEntity {
    @ManyToOne(optional=false) @JoinColumn(name="farm_id") private AquacultureFarm farm;
    @Column(nullable=false) private String name;
    @Column(name="area_m2") private Double areaM2;
    @Column(name="depth_m") private Double depthM;
    @Column(name="volume_m3") private Double volumeM3;
    @Column(nullable=false) private String status = "ACTIVE";
    public AquacultureFarm getFarm(){return farm;} public void setFarm(AquacultureFarm farm){this.farm=farm;}
    public String getName(){return name;} public void setName(String name){this.name=name;}
    public Double getAreaM2(){return areaM2;} public void setAreaM2(Double areaM2){this.areaM2=areaM2;}
    public Double getDepthM(){return depthM;} public void setDepthM(Double depthM){this.depthM=depthM;}
    public Double getVolumeM3(){return volumeM3;} public void setVolumeM3(Double volumeM3){this.volumeM3=volumeM3;}
    public String getStatus(){return status;} public void setStatus(String status){this.status=status;}
}
