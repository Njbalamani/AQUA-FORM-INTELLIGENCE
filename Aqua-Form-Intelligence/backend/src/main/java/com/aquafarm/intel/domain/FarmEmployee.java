package com.aquafarm.intel.domain;
import jakarta.persistence.*;
@Entity @Table(name="farm_employees")
public class FarmEmployee extends BaseEntity {
    @ManyToOne(optional=false) @JoinColumn(name="farm_id") private AquacultureFarm farm;
    @Column(name="full_name", nullable=false) private String fullName;
    private String email;
    @Column(name="role_title") private String roleTitle;
    private String phone;
    @Column(nullable=false) private boolean active = true;
    public AquacultureFarm getFarm(){return farm;} public void setFarm(AquacultureFarm farm){this.farm=farm;}
    public String getFullName(){return fullName;} public void setFullName(String fullName){this.fullName=fullName;}
    public String getEmail(){return email;} public void setEmail(String email){this.email=email;}
    public String getRoleTitle(){return roleTitle;} public void setRoleTitle(String roleTitle){this.roleTitle=roleTitle;}
    public String getPhone(){return phone;} public void setPhone(String phone){this.phone=phone;}
    public boolean isActive(){return active;} public void setActive(boolean active){this.active=active;}
}
