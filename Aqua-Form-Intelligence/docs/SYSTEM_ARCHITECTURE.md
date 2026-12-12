# System Architecture

## Components
- **Frontend (React/TS/Vite)**: operator dashboard, forms, charts, 3D pond.
- **Backend (Spring Boot/Java 21)**: auth/RBAC, CRUD, validation, MQTT ingest, alerting, AI orchestration, audit.
- **AI Engine (FastAPI/Python)**: anomaly/forecast/growth/harvest/feed/equipment/image screening.
- **PostgreSQL**: system-of-record.
- **Redis**: configured for cache/realtime extension.
- **Mosquitto**: MQTT broker for telemetry.
- **Simulator**: publishes simulated telemetry.

## Diagram
```mermaid
flowchart LR
  User-->Frontend
  Frontend-->Backend
  Simulator-->MQTT
  MQTT-->Backend
  Backend-->Postgres[(PostgreSQL)]
  Backend-->Redis[(Redis)]
  Backend-->AI[AI Engine]
  AI-->Backend
```

## Boundaries
- Frontend never talks directly to DB/MQTT.
- AI engine has no direct DB access; backend proxies and stores history.
- MQTT payloads are validated (device token hash) before persistence.
