package com.aquafarm.intel.domain;
import jakarta.persistence.*;
import java.time.LocalTime;
@Entity @Table(name="feeding_schedules")
public class FeedingSchedule extends BaseEntity {
    @ManyToOne(optional=false) @JoinColumn(name="batch_id") private StockingBatch batch;
    @Column(name="feed_type", nullable=false) private String feedType;
    @Column(name="quantity_kg", nullable=false) private Double quantityKg;
    @Column(name="frequency_per_day", nullable=false) private Integer frequencyPerDay = 1;
    @Column(name="scheduled_time") private LocalTime scheduledTime;
    @Column(columnDefinition="text") private String instructions;
    @Column(nullable=false) private boolean active = true;
    public StockingBatch getBatch(){return batch;} public void setBatch(StockingBatch v){this.batch=v;}
    public String getFeedType(){return feedType;} public void setFeedType(String v){this.feedType=v;}
    public Double getQuantityKg(){return quantityKg;} public void setQuantityKg(Double v){this.quantityKg=v;}
    public Integer getFrequencyPerDay(){return frequencyPerDay;} public void setFrequencyPerDay(Integer v){this.frequencyPerDay=v;}
    public LocalTime getScheduledTime(){return scheduledTime;} public void setScheduledTime(LocalTime v){this.scheduledTime=v;}
    public String getInstructions(){return instructions;} public void setInstructions(String v){this.instructions=v;}
    public boolean isActive(){return active;} public void setActive(boolean v){this.active=v;}
}
