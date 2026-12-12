# ERD (Text)

- app_user (1) -> (many) audit_log.user_id
- aquaculture_farm (1) -> (many) farm_employee, pond, tank, sensor_device, feed_inventory, equipment, alert
- pond/tank (1) -> (many) stocking_batch, sensor_device, water_quality_reading, alert
- fish_species (1) -> (many) stocking_batch
- stocking_batch (1) -> (many) fish_observation, growth_sample, harvest_record, feeding_schedule, feed_consumption, health_assessment, treatment_record, production_forecast
- sensor_device (1) -> (many) water_quality_reading
- feed_inventory (1) -> (many) feeding_schedule, feed_consumption
- equipment (1) -> (many) equipment_telemetry
- fish_observation (1) -> (many) health_assessment
- alert optionally links farm/pond/reading

See `backend/src/main/resources/db/migration/V1__init.sql` for exact columns/indexes.
