package com.aquafarm.intel.domain;
import jakarta.persistence.*;
import java.util.UUID;

@Entity @Table(name = "users")
public class User {
    @Id @GeneratedValue
    private UUID id;
    @Column(nullable=false, unique=true)
    private String username;
    @Column(name="password_hash", nullable=false)
    private String passwordHash;
    @Column(name="full_name", nullable=false)
    private String fullName;
    @Enumerated(EnumType.STRING) @Column(nullable=false)
    private Role role;
    @Column(nullable=false)
    private boolean enabled = true;
    public UUID getId(){return id;} public void setId(UUID id){this.id=id;}
    public String getUsername(){return username;} public void setUsername(String username){this.username=username;}
    public String getPasswordHash(){return passwordHash;} public void setPasswordHash(String passwordHash){this.passwordHash=passwordHash;}
    public String getFullName(){return fullName;} public void setFullName(String fullName){this.fullName=fullName;}
    public Role getRole(){return role;} public void setRole(Role role){this.role=role;}
    public boolean isEnabled(){return enabled;} public void setEnabled(boolean enabled){this.enabled=enabled;}
}
