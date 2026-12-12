package com.aquafarm.intel.domain;
import jakarta.persistence.*;
import java.time.LocalDate;
@Entity @Table(name="equipment")
public class Equipment extends BaseEntity {
    @ManyToOne(optional=false) @JoinColumn(name="farm_id") private AquacultureFarm farm;
    @ManyToOne @JoinColumn(name="pond_id") private Pond pond;
    @ManyToOne @JoinColumn(name="tank_id") private Tank tank;
    @Column(nullable=false) private String name;
    @Column(name="equipment_type", nullable=false) private String equipmentType;
    @Column(nullable=false) private String status = "OPERATIONAL";
    @Column(name="installed_at") private LocalDate installedAt;
    @Column(name="last_maintenance_at") private LocalDate lastMaintenanceAt;
    @Column(name="next_maintenance_at") private LocalDate nextMaintenanceAt;
    @Column(columnDefinition="text") private String notes;
    public AquacultureFarm getFarm(){return farm;} public void setFarm(AquacultureFarm v){this.farm=v;}
    public Pond getPond(){return pond;} public void setPond(Pond v){this.pond=v;}
    public Tank getTank(){return tank;} public void setTank(Tank v){this.tank=v;}
    public String getName(){return name;} public void setName(String v){this.name=v;}
    public String getEquipmentType(){return equipmentType;} public void setEquipmentType(String v){this.equipmentType=v;}
    public String getStatus(){return status;} public void setStatus(String v){this.status=v;}
    public LocalDate getInstalledAt(){return installedAt;} public void setInstalledAt(LocalDate v){this.installedAt=v;}
    public LocalDate getLastMaintenanceAt(){return lastMaintenanceAt;} public void setLastMaintenanceAt(LocalDate v){this.lastMaintenanceAt=v;}
    public LocalDate getNextMaintenanceAt(){return nextMaintenanceAt;} public void setNextMaintenanceAt(LocalDate v){this.nextMaintenanceAt=v;}
    public String getNotes(){return notes;} public void setNotes(String v){this.notes=v;}
}
