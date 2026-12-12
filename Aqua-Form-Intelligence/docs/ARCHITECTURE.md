# AquaFarm Intelligence ? Architecture

## High-Level Components
- **React + TypeScript frontend (Vite, Nginx)**: dashboard, CRUD workflows, charts, 3D pond view, AI/advisory UI.
- **Spring Boot backend (Java 21)**: REST APIs, JWT auth/RBAC, business logic, PostgreSQL/JPA, Redis-ready config, MQTT ingestion, audit logging, AI-service integration.
- **FastAPI AI service (Python)**: model endpoints for water anomaly/forecast, growth, harvest, feed recommendation, equipment failure risk, fish-image screening. Returns confidence/limitations/disclaimer.
- **PostgreSQL**: primary relational store (Flyway migration).
- **Redis**: configured for caching/rate/real-time extension (infrastructure ready).
- **Mosquitto (MQTT)**: IoT broker for sensor/equipment telemetry (`aquafarm/telemetry/#`).
- **Simulator**: publishes realistic simulated telemetry (`simulated=true`) for demos.

## Data Flow
1. Sensors/simulator publish MQTT JSON to `aquafarm/telemetry/{deviceId}/{metric}`.
2. Backend MQTT inbound adapter validates device token hash, stores reading/telemetry, marks simulated flag, evaluates thresholds, creates alerts, audits ingestion.
3. Frontend calls backend REST APIs (JWT) for dashboard/CRUD/alerts/analytics.
4. Backend calls AI service for predictions; stores prediction history and (for forecast/health) domain records.
5. Users review AI outputs before operational actions (feeding/health interventions).

## Security
- JWT stateless auth, BCrypt passwords, role-based access (`ADMIN/FARM_MANAGER/TECHNICIAN/VIEWER`).
- MQTT device token hash validation per registered sensor.
- Secrets/config via environment variables (`.env.example`).
- Audit logs for key actions and AI requests.

## Decision-Support Guardrails
- Fish-image result is a **possible health-risk indicator, not a confirmed diagnosis**.
- Feeding recommendations require authorized personnel review.
- Simulated data is clearly labeled.
