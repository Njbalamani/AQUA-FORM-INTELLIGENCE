package com.aquafarm.intel.service;

import com.aquafarm.intel.domain.*;
import com.aquafarm.intel.repo.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.type.TypeReference;
import org.slf4j.*;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Map;

@Service
public class MqttIngestService {
  private static final Logger log = LoggerFactory.getLogger(MqttIngestService.class);
  private final WaterQualitySensorRepository sensors;
  private final WaterQualityService wqService;
  private final EquipmentRepository equipment;
  private final EquipmentTelemetryRepository telemetry;
  private final ObjectMapper mapper;

  public MqttIngestService(WaterQualitySensorRepository sensors, WaterQualityService wqService, EquipmentRepository equipment, EquipmentTelemetryRepository telemetry, ObjectMapper mapper) {
    this.sensors = sensors;
    this.wqService = wqService;
    this.equipment = equipment;
    this.telemetry = telemetry;
    this.mapper = mapper;
  }

  public void handle(org.springframework.messaging.Message<?> message) {
    String topic = String.valueOf(message.getHeaders().get("mqtt_receivedTopic"));
    Object payloadObj = message.getPayload();
    String payload = payloadObj instanceof byte[] ? new String((byte[]) payloadObj, StandardCharsets.UTF_8) : String.valueOf(payloadObj);
    handle(topic, payload);
  }

  public void handle(String topic, String payload) {
    try {
      Map<String, Object> m = mapper.readValue(payload, new TypeReference<Map<String, Object>>() {});
      String type = String.valueOf(m.getOrDefault("type", "water_quality"));
      if ("equipment".equals(type)) { handleEquipment(m); return; }

      String deviceId = String.valueOf(m.get("deviceId"));
      var sensorOpt = sensors.findByDeviceId(deviceId);
      if (sensorOpt.isEmpty()) { log.warn("Unknown deviceId {} on topic {}", deviceId, topic); return; }
      WaterQualitySensor sensor = sensorOpt.get();
      String token = m.get("deviceToken") == null ? null : String.valueOf(m.get("deviceToken"));
      if (sensor.getAuthTokenHash() != null) {
        if (token == null || !sensor.getAuthTokenHash().equals(Integer.toHexString(token.hashCode()))) {
          log.warn("Invalid token for device {}", deviceId);
          return;
        }
      }
      WaterQualityReading r = new WaterQualityReading();
      r.setSensor(sensor);
      r.setPond(sensor.getPond());
      r.setTank(sensor.getTank());
      r.setMetric(String.valueOf(m.get("metric")).toLowerCase());
      r.setValue(Double.valueOf(String.valueOf(m.get("value"))));
      r.setUnit(m.get("unit") == null ? null : String.valueOf(m.get("unit")));
      r.setRecordedAt(m.get("recordedAt") == null ? Instant.now() : Instant.parse(String.valueOf(m.get("recordedAt"))));
      r.setSource("MQTT");
      r.setSimulated(Boolean.TRUE.equals(m.get("simulated")) || "true".equalsIgnoreCase(String.valueOf(m.get("simulated"))));
      wqService.ingest(r);
      log.info("Ingested MQTT reading device={} metric={} value={}", deviceId, r.getMetric(), r.getValue());
    } catch (Exception e) {
      log.error("MQTT ingest failed topic={} payload={}", topic, payload, e);
    }
  }

  private void handleEquipment(Map<String, Object> m) {
    try {
      var eq = equipment.findById(java.util.UUID.fromString(String.valueOf(m.get("equipmentId")))).orElse(null);
      if (eq == null) return;
      EquipmentTelemetry t = new EquipmentTelemetry();
      t.setEquipment(eq);
      t.setMetric(String.valueOf(m.get("metric")));
      t.setValue(Double.valueOf(String.valueOf(m.get("value"))));
      t.setUnit(m.get("unit") == null ? null : String.valueOf(m.get("unit")));
      t.setRecordedAt(m.get("recordedAt") == null ? Instant.now() : Instant.parse(String.valueOf(m.get("recordedAt"))));
      t.setSimulated(Boolean.TRUE.equals(m.get("simulated")) || "true".equalsIgnoreCase(String.valueOf(m.get("simulated"))));
      telemetry.save(t);
    } catch (Exception e) {
      log.error("Equipment telemetry ingest failed", e);
    }
  }
}
