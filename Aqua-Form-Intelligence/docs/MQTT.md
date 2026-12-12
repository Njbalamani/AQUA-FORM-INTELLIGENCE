# MQTT / IoT Integration

## Broker
- Mosquitto container (`mqtt`), port `1883` (host-mapped via `MQTT_PORT`).
- Auth enabled. Backend/simulator use `MQTT_USERNAME`/`MQTT_PASSWORD`.
- Device telemetry is additionally validated by backend using per-sensor `deviceToken` hash.

## Topic
`aquafarm/telemetry/{deviceId}/{metric}`

## Water Quality Payload
```json
{
  "type": "water_quality",
  "deviceId": "sim-pond-a-01",
  "deviceToken": "<issued-token>",
  "metric": "temperature",
  "value": 28.4,
  "unit": "C",
  "recordedAt": "2026-01-01T00:00:00Z",
  "simulated": true
}
```

## Equipment Telemetry Payload
```json
{
  "type": "equipment",
  "deviceId": "sim-pond-a-01",
  "equipmentId": "<uuid>",
  "metric": "vibration",
  "value": 2.1,
  "unit": "mm/s",
  "recordedAt": "2026-01-01T00:00:00Z",
  "simulated": true
}
```

## Notes
- Readings with unknown/invalid device token are rejected.
- Simulated messages must set `"simulated": true`.
- Threshold breaches create `alert` records and audit events.
