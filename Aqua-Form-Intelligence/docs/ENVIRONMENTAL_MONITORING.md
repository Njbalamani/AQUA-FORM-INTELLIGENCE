# Environmental Monitoring

## Implemented
- Water-environment telemetry: temperature, pH, dissolved oxygen, salinity, turbidity, ammonia (payload-driven).
- Equipment telemetry: metric/value/unit records for operational equipment.
- Farm/pond/tank context for all records.
- Alerting for threshold breaches.

## Workflow
Sensors/simulator -> MQTT -> backend validation -> DB storage -> dashboard/alerts -> optional AI risk analysis.

## Planned/Extendable
- Weather API integration, geospatial maps, satellite inputs, automated aerator control loops (not implemented).
