# Database Design

## Source of truth
Flyway migration: `backend/src/main/resources/db/migration/V1__init.sql`.

## Main Entities
- `users` (auth/RBAC)
- `farms`, `farm_employees`, `ponds`, `tanks`, `species`, `stocking_batches`
- `water_quality_sensors`, `water_quality_readings`, `water_quality_alerts`
- `feed_inventory`, `feeding_schedules`, `feed_consumption`
- `growth_samples`, `harvest_records`
- `equipment`, `equipment_telemetry`
- `fish_observations`, `health_assessments`, `treatment_records`
- `production_forecasts`, `ai_prediction_history`, `audit_log`

## Relationships (summary)
- Farm 1-N ponds/tanks/employees/batches/sensors/equipment/feed inventory.
- Pond/Tank 1-N batches/readings/alerts.
- Batch 1-N observations/growth/harvest/feeding/health/treatments/forecasts.
- Sensor 1-N readings; Observation 1-N health assessments.

## Notes
- UUID IDs, timestamps, FK constraints, indexes on telemetry/alerts/batch lookups.
