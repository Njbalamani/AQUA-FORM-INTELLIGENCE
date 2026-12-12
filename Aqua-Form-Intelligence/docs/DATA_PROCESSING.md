# Data Processing

## Ingestion
- MQTT JSON payloads (water_quality/equipment) and API-submitted records.
- Simulator generates realistic random-walk values and occasional anomalies.

## Validation
- Required fields checked (deviceId/metric/value).
- Device token hash verification.
- Numeric parsing and timestamp normalization (ISO-8601).
- Simulated flag preserved.

## Storage
- PostgreSQL via JPA/Flyway schema.
- Uploaded images stored under `data/uploads/`.

## Analysis
- Threshold rules for alerts.
- AI engine computes advisory anomaly/forecast/growth/harvest/feed/equipment/image outputs.

## Auditability
- Audit log records key actions.
- AI prediction history stored for traceability.
