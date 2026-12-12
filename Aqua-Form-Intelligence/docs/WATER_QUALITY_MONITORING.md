# Water Quality Monitoring

## Implemented
- Sensor registry (device ID/type/unit, pond/tank/farm association, simulated flag).
- MQTT ingestion topic: `aquafarm/telemetry/{deviceId}/{metric}`.
- Manual/API readings supported via backend model/endpoints.
- Threshold evaluation creates alerts; alerts can be acknowledged/resolved.
- Dashboard charts for recent readings and alert visibility.

## Parameters handled (when provided by sensor/payload)
Temperature, pH, dissolved oxygen, salinity, turbidity, ammonia (and other numeric metrics stored as readings).

## Validation & Integrity
- Device token hash validation for MQTT ingest.
- Payload parsing with metric/value/timestamp handling.
- Simulated data marked `simulated=true`.

## Not claimed
No laboratory certification, drinking-water compliance certification, or guaranteed sensor accuracy.
