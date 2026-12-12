package com.aquafarm.intel.config;

import com.aquafarm.intel.domain.*;
import com.aquafarm.intel.repo.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;

@Configuration
public class SeedConfig {
  @Bean
  CommandLineRunner seed(UserRepository users, AquacultureFarmRepository farms, SpeciesRepository species, PondRepository ponds, TankRepository tanks,
      StockingBatchRepository batches, WaterQualitySensorRepository sensors, EquipmentRepository equipment, FeedInventoryRepository inventory, PasswordEncoder enc) {
    return args -> {
      if (users.count() == 0) {
        User admin = new User(); admin.setUsername("admin"); admin.setPasswordHash(enc.encode("Admin@123")); admin.setFullName("Farm Admin"); admin.setRole(Role.ADMIN); users.save(admin);
        User mgr = new User(); mgr.setUsername("manager"); mgr.setPasswordHash(enc.encode("Manager@123")); mgr.setFullName("Farm Manager"); mgr.setRole(Role.FARM_MANAGER); users.save(mgr);
      }
      if (farms.count() == 0) {
        AquacultureFarm f = new AquacultureFarm(); f.setName("BlueDelta Aquafarm"); f.setLocation("Coastal Demo Site"); f.setDescription("Demo farm (simulated telemetry enabled)."); farms.save(f);

        Species sp = new Species(); sp.setCommonName("Tilapia"); sp.setScientificName("Oreochromis niloticus"); sp.setType("FISH"); sp.setOptimalTempMin(26.0); sp.setOptimalTempMax(30.0); sp.setOptimalPhMin(6.5); sp.setOptimalPhMax(8.5); sp.setOptimalDoMin(5.0); species.save(sp);

        Pond p = new Pond(); p.setFarm(f); p.setName("Pond A"); p.setAreaM2(1200.0); p.setDepthM(1.8); p.setVolumeM3(2160.0); ponds.save(p);
        Tank t = new Tank(); t.setFarm(f); t.setName("Hatchery Tank 1"); t.setCapacityLiters(5000.0); t.setTankType("HATCHERY"); tanks.save(t);

        StockingBatch b = new StockingBatch(); b.setFarm(f); b.setPond(p); b.setSpecies(sp); b.setBatchCode("TIL-2026-001"); b.setQuantity(2000); b.setStockedAt(LocalDate.now().minusDays(45)); b.setExpectedHarvestAt(LocalDate.now().plusDays(75)); b.setInitialAvgWeightG(12.0); b.setStatus(BatchStatus.ACTIVE); batches.save(b);

        WaterQualitySensor s1 = new WaterQualitySensor(); s1.setFarm(f); s1.setPond(p); s1.setDeviceId("pond-a-multiprobe-01"); s1.setSensorType("MULTI"); s1.setUnit("various"); s1.setSimulated(true); sensors.save(s1);

        Equipment e = new Equipment(); e.setFarm(f); e.setPond(p); e.setName("Aerator A1"); e.setEquipmentType("AERATOR"); e.setStatus("OPERATIONAL"); e.setInstalledAt(LocalDate.now().minusMonths(6)); e.setNextMaintenanceAt(LocalDate.now().plusDays(20)); equipment.save(e);

        FeedInventory inv = new FeedInventory(); inv.setFarm(f); inv.setFeedName("Starter Pellets 32%"); inv.setFeedType("PELLET"); inv.setQuantityKg(500.0); inv.setReorderLevelKg(100.0); inv.setUnitCostPerKg(1.2); inventory.save(inv);
      }
    };
  }
}
