# Troubleshooting

## Backend won't start
- Check Java 21 and DB env vars.
- Ensure Postgres reachable (`POSTGRES_*`).
- Flyway migration errors: inspect SQL and DB permissions.

## Frontend can't reach API
- Verify `VITE_API_BASE`.
- Check backend CORS `CORS_ORIGINS`.
- Confirm backend port mapping.

## No MQTT readings
- Confirm Mosquitto container healthy.
- Check MQTT credentials in `.env`.
- Ensure payload includes valid `deviceId` and `deviceToken`.
- Confirm topic `aquafarm/telemetry/{deviceId}/{metric}`.

## AI calls fail
- Confirm AI engine `/health`.
- Backend `AI_BASE_URL` must point to AI service.

## Docker build issues
- Run `docker info` (engine must be healthy).
- Rebuild: `docker compose build --no-cache`.
- On Windows, restart Docker Desktop if engine pipe errors occur.
