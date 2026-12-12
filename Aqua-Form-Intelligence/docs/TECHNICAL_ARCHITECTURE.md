# Technical Architecture

## Frontend
- `frontend/src/App.tsx` routes protected pages.
- `frontend/src/api.ts` centralizes REST calls + JWT token.
- Pages: Dashboard, Farms, Water, Health, Feeding, Growth, Equipment, AI.
- 3D: `components/PondScene.tsx` (React Three Fiber).

## Backend
- `controller/`: REST endpoints.
- `service/`: business logic (`WaterQualityService`, `MqttIngestService`, `AiClient`, `AuditService`).
- `repo/`: Spring Data JPA repositories.
- `domain/`: entities/enums.
- `security/`: JWT util/filter, user details, security config.
- `config/`: MQTT integration and seed data.
- Migration: `resources/db/migration/V1__init.sql`.

## AI Engine
- `ai-engine/app/main.py` FastAPI app.
- Uses NumPy/pandas for trend/anomaly logic; OpenCV/Pillow for image heuristics.
- Returns `confidence`, explanation, `modelVersion`, and disclaimer.

## Deployment
- Dockerfiles for frontend/backend/ai-engine/simulator.
- `docker-compose.yml` orchestrates services and env config.
