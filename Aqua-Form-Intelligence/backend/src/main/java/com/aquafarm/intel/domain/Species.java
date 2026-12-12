package com.aquafarm.intel.domain;
import jakarta.persistence.*;
import java.util.UUID;
@Entity @Table(name="species")
public class Species {
    @Id @GeneratedValue private UUID id;
    @Column(name="common_name", nullable=false) private String commonName;
    @Column(name="scientific_name") private String scientificName;
    @Column(nullable=false) private String type;
    @Column(name="optimal_temp_min") private Double optimalTempMin;
    @Column(name="optimal_temp_max") private Double optimalTempMax;
    @Column(name="optimal_ph_min") private Double optimalPhMin;
    @Column(name="optimal_ph_max") private Double optimalPhMax;
    @Column(name="optimal_do_min") private Double optimalDoMin;
    @Column(columnDefinition="text") private String notes;
    public UUID getId(){return id;} public void setId(UUID id){this.id=id;}
    public String getCommonName(){return commonName;} public void setCommonName(String v){this.commonName=v;}
    public String getScientificName(){return scientificName;} public void setScientificName(String v){this.scientificName=v;}
    public String getType(){return type;} public void setType(String v){this.type=v;}
    public Double getOptimalTempMin(){return optimalTempMin;} public void setOptimalTempMin(Double v){this.optimalTempMin=v;}
    public Double getOptimalTempMax(){return optimalTempMax;} public void setOptimalTempMax(Double v){this.optimalTempMax=v;}
    public Double getOptimalPhMin(){return optimalPhMin;} public void setOptimalPhMin(Double v){this.optimalPhMin=v;}
    public Double getOptimalPhMax(){return optimalPhMax;} public void setOptimalPhMax(Double v){this.optimalPhMax=v;}
    public Double getOptimalDoMin(){return optimalDoMin;} public void setOptimalDoMin(Double v){this.optimalDoMin=v;}
    public String getNotes(){return notes;} public void setNotes(String v){this.notes=v;}
}
