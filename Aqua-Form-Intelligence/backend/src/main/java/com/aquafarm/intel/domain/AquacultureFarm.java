package com.aquafarm.intel.domain;
import jakarta.persistence.*;
@Entity @Table(name="aquaculture_farms")
public class AquacultureFarm extends BaseEntity {
    @Column(nullable=false) private String name;
    private String location;
    @Column(columnDefinition="text") private String description;
    public String getName(){return name;} public void setName(String name){this.name=name;}
    public String getLocation(){return location;} public void setLocation(String location){this.location=location;}
    public String getDescription(){return description;} public void setDescription(String description){this.description=description;}
}
