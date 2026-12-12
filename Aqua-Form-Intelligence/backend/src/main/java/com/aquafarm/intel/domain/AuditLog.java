package com.aquafarm.intel.domain;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;
@Entity @Table(name="audit_logs")
public class AuditLog {
    @Id @GeneratedValue private UUID id;
    private String username;
    @Column(nullable=false) private String action;
    @Column(name="entity_type") private String entityType;
    @Column(name="entity_id") private String entityId;
    @Column(columnDefinition="text") private String details;
    @Column(name="created_at", nullable=false) private Instant createdAt = Instant.now();
    public UUID getId(){return id;} public void setId(UUID id){this.id=id;}
    public String getUsername(){return username;} public void setUsername(String v){this.username=v;}
    public String getAction(){return action;} public void setAction(String v){this.action=v;}
    public String getEntityType(){return entityType;} public void setEntityType(String v){this.entityType=v;}
    public String getEntityId(){return entityId;} public void setEntityId(String v){this.entityId=v;}
    public String getDetails(){return details;} public void setDetails(String v){this.details=v;}
    public Instant getCreatedAt(){return createdAt;} public void setCreatedAt(Instant v){this.createdAt=v;}
}
