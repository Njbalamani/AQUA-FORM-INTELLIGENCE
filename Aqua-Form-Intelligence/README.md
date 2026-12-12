# Aqua-Form-Intelligence — Technical Manual

<div align="center">
  <img src="./assets/branding/banner.svg" alt="Aqua-Form-Intelligence banner" width="100%" />
</div>

> Production-style aquaculture intelligence platform inside the required dedicated project folder: `Aqua-Form-Intelligence/`.

## 1. Project Overview

Aqua-Form-Intelligence is a full-stack platform for aquaculture operations and water-intelligence workflows. It combines:
- a Spring Boot backend (Java 21) for secure REST APIs, business rules, persistence, and MQTT ingestion,
- a FastAPI AI engine (Python) for advisory predictions/screening,
- a React + TypeScript dashboard for operations, analytics, and 3D pond visualization,
- PostgreSQL/Redis/Mosquitto infrastructure via Docker Compose.

### Problem Statement
Aquaculture operations suffer when water-quality signals, feeding, growth, health observations, and equipment status are tracked in disconnected systems. Delayed detection increases risk to stock, cost, and yield.

### Objectives & Scope
- Centralize farm/pond/tank/batch operations.
- Ingest and monitor water telemetry (MQTT/manual records).
- Generate threshold alerts and operational visibility.
- Provide AI decision-support (not autonomous control/diagnosis).
- Support feeding/growth/harvest/equipment tracking and auditability.

## 2. Actual Implemented Modules

| Module | Status | Implementation |
|---|---|---|
| Farm/pond/tank/species/batch CRUD | Implemented | Spring controllers + JPA entities/repos |
| Water sensors/readings/alerts | Implemented | Sensor registry, reading ingest, threshold alerts, ack/resolve |
| MQTT telemetry ingestion | Implemented | Spring Integration MQTT inbound (`aquafarm/telemetry/#`) + device token hash check |
| Fish observations & image upload | Implemented | Observation endpoints + local file storage (`data/uploads`) |
| AI water anomaly/forecast | Implemented | FastAPI endpoints + backend proxy/history |
| AI growth/harvest/feed/equipment | Implemented | FastAPI heuristic/statistical models + backend endpoints |
| Fish image screening | Implemented (advisory) | OpenCV/Pillow heuristic; labeled non-diagnostic |
| Feeding/growth/harvest records | Implemented | CRUD/list endpoints and dashboard forms |
| Equipment & telemetry | Implemented | Equipment records + telemetry storage/API |
| Audit & prediction history | Implemented | Audit log + AI prediction history |
| Auth/RBAC | Implemented | JWT + BCrypt + roles (ADMIN/FARM_MANAGER/TECHNICIAN/VIEWER) |
| 3D pond visualization | Implemented | React Three Fiber component |

## 3. Architecture

### 3.1 Frontend
- Location: `frontend/`
- Stack: React 18, TypeScript, Vite, React Router, Recharts, @react-three/fiber + drei.
- Key UI: Login, dashboard KPIs/charts/3D pond, water quality/alerts, health image screening, feeding, growth/harvest, equipment, AI insights/audit.
- API client: `frontend/src/api.ts` (`VITE_API_BASE`, JWT bearer token in localStorage).

### 3.2 Backend
- Location: `backend/` (Spring Boot 3.3, Java 21, Maven).
- Layers: controllers (`controller/`), services (`service/`), repos (`repo/`), domain/entities (`domain/`), security/config.
- Security: stateless JWT filter, BCrypt passwords, role-based route rules in `SecurityConfig`.
- Data: JPA + PostgreSQL, Flyway migration `V1__init.sql`.
- MQTT: `MqttConfig` subscribes to topic; `MqttIngestService` validates payload/device token and stores readings/telemetry.
- AI integration: `AiClient` calls AI engine; `AiController` stores prediction history and domain records.

### 3.3 AI Engine
- Location: `ai-engine/` (FastAPI).
- Endpoints: `/health`, `/model-card`, `/predict/water-quality/anomaly`, `/predict/water-quality/forecast`, `/predict/growth`, `/predict/harvest`, `/predict/feeding`, `/predict/equipment-failure`, `/predict/fish-health-image`.
- Model style: baseline heuristic/statistical/image heuristics (v0.1.0-demo) with confidence/explanation/disclaimer.
- Limitation: not calibrated clinical/production ML; requires real labeled data and validation before production use.

### 3.4 Database
- PostgreSQL schema managed by Flyway (`backend/src/main/resources/db/migration/V1__init.sql`).
- Core tables: users, farms, employees, ponds, tanks, species, stocking_batches, sensors/readings/alerts, feed inventory/schedule/consumption, growth/harvest, equipment/telemetry, observations/health assessments/treatments, forecasts, ai_prediction_history, audit_log.

### 3.5 Integrations
- MQTT broker config: `integrations/mqtt/mosquitto/`.
- Simulator: `integrations/simulator/simulator.py` publishes realistic telemetry with `"simulated": true`.

## 4. Directory Structure

```text
Aqua-Form-Intelligence/
├── frontend/                 # React + TS dashboard
├── backend/                  # Spring Boot API (Java 21)
├── ai-engine/                # FastAPI AI decision-support service
├── database/                 # DB notes/migration pointer
├── data/uploads/             # Uploaded observation images
├── integrations/
│   ├── mqtt/                 # Mosquitto config/entrypoint
│   └── simulator/            # MQTT simulator
├── docs/                     # Technical documentation
├── assets/                   # Banners/diagrams/screenshots
├── tests/                    # Test folders (placeholders + manual validation evidence in docs)
├── scripts/                  # Utility scripts
├── docker-compose.yml
├── .env.example
├── LICENSE
└── README.md
```

## 5. Installation & Run Commands

### Prerequisites
- Docker + Docker Compose (recommended)
- Or local: Java 21, Maven, Node 20+, Python 3.11+

### Environment
```bash
cp .env.example .env
# edit secrets before real deployment
```

### Run with Docker (full stack)
```bash
docker compose up --build -d
docker compose ps
docker compose logs -f backend
docker compose down
```
Services: frontend `http://localhost:5173`, backend `http://localhost:8080`, AI `http://localhost:8001`, Postgres `5432`, Redis `6379`, MQTT `1883`.

### Run locally (dev)
Backend:
```bash
cd backend
mvn spring-boot:run
```
AI engine:
```bash
cd ai-engine
python -m venv .venv
# Windows: .venv\Scripts\activate
pip install -r requirements.txt
uvicorn app.main:app --host 0.0.0.0 --port 8001 --reload
```
Frontend:
```bash
cd frontend
npm install
npm run dev
```
Simulator (optional):
```bash
cd integrations/simulator
pip install -r requirements.txt
python simulator.py
```

## 6. Validation / Testing (actual)

Executed in this workspace:
- Backend: `mvn -DskipTests package` (PASS, Java 21).
- Frontend: `npm run build` (PASS, Vite production build).
- AI engine: `python -m py_compile ai-engine/app/main.py` (PASS).
- Simulator: `python -m py_compile integrations/simulator/simulator.py` (PASS).
- Docker config: `docker compose config` (PASS).

Not fully completed in this environment:
- Docker runtime E2E bring-up failed because Docker Desktop Linux engine API returned 500 during build/start; rerun on a healthy Docker host.
- No full automated JUnit/pytest suite was added yet (test folders and manual E2E checklist provided).

## 7. Security

- JWT auth + RBAC; BCrypt password hashing.
- Secrets via env vars; `.env.example` provided; no real secrets committed.
- MQTT telemetry requires registered device token (hash checked).
- Audit logging for key actions/AI requests.
- Responsible-use guardrails: advisory AI only, no diagnosis claim, no compliance certification claim.

## 8. API (high level)

- Auth: `/api/auth/register`, `/api/auth/login`, `/api/auth/me`
- Core: `/api/farms`, `/api/ponds`, `/api/tanks`, `/api/species`, `/api/batches`
- Water/IoT: `/api/water-quality/*`, `/api/alerts/*` (ack/resolve), MQTT ingest
- Ops: `/api/feeding/*`, `/api/growth`, `/api/harvests`, `/api/equipment*`, `/api/observations*`, `/api/treatments*`
- AI: `/api/ai/*` (forecast/anomaly/growth/harvest/feeding/equipment/fish-image) + `/api/ai/history`
- Audit/Dashboard: `/api/audit`, `/api/dashboard/summary`

See [docs/API_DOCUMENTATION.md](./docs/API_DOCUMENTATION.md).

## 9. Troubleshooting

- Backend fails DB connect: verify Postgres is up and `.env` matches `application.yml`.
- MQTT not ingesting: check Mosquitto health, credentials, topic `aquafarm/telemetry/#`, device token.
- Frontend can't call API: set `VITE_API_BASE` and CORS (`CORS_ORIGINS`).
- Docker build fails: confirm Docker engine is healthy (`docker info`) and retry `docker compose up --build`.

## 10. License & Author

- MIT License: [LICENSE](./LICENSE)
- Copyright (c) 2026 N J Bala Manikantan
- GitHub: https://github.com/Njbalamani
