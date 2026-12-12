package com.aquafarm.intel.domain;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;
@Entity @Table(name="water_quality_sensors")
public class WaterQualitySensor {
    @Id @GeneratedValue private UUID id;
    @ManyToOne(optional=false) @JoinColumn(name="farm_id") private AquacultureFarm farm;
    @ManyToOne @JoinColumn(name="pond_id") private Pond pond;
    @ManyToOne @JoinColumn(name="tank_id") private Tank tank;
    @Column(name="device_id", nullable=false, unique=true) private String deviceId;
    @Column(name="sensor_type", nullable=false) private String sensorType;
    private String unit;
    @Column(nullable=false) private String status = "ACTIVE";
    @Column(name="auth_token_hash") private String authTokenHash;
    @Column(name="last_seen_at") private Instant lastSeenAt;
    @Column(name="installed_at", nullable=false) private Instant installedAt = Instant.now();
    @Column(nullable=false) private boolean simulated = false;
    public UUID getId(){return id;} public void setId(UUID id){this.id=id;}
    public AquacultureFarm getFarm(){return farm;} public void setFarm(AquacultureFarm v){this.farm=v;}
    public Pond getPond(){return pond;} public void setPond(Pond v){this.pond=v;}
    public Tank getTank(){return tank;} public void setTank(Tank v){this.tank=v;}
    public String getDeviceId(){return deviceId;} public void setDeviceId(String v){this.deviceId=v;}
    public String getSensorType(){return sensorType;} public void setSensorType(String v){this.sensorType=v;}
    public String getUnit(){return unit;} public void setUnit(String v){this.unit=v;}
    public String getStatus(){return status;} public void setStatus(String v){this.status=v;}
    public String getAuthTokenHash(){return authTokenHash;} public void setAuthTokenHash(String v){this.authTokenHash=v;}
    public Instant getLastSeenAt(){return lastSeenAt;} public void setLastSeenAt(Instant v){this.lastSeenAt=v;}
    public Instant getInstalledAt(){return installedAt;} public void setInstalledAt(Instant v){this.installedAt=v;}
    public boolean isSimulated(){return simulated;} public void setSimulated(boolean v){this.simulated=v;}
}
