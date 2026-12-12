<div align="center">

<img src="./Aqua-Form-Intelligence/assets/branding/banner.svg" alt="AQUA-FORM-INTELLIGENCE banner" width="100%" />

# AQUA-FORM-INTELLIGENCE

### AI-Powered Aquaculture & Smart Water Intelligence Platform

*Monitor water. Predict risk. Protect stock. Optimize farm decisions.*

[![Java](https://img.shields.io/badge/Java-21-0A3D62?style=for-the-badge&logo=openjdk&logoColor=white)](./Aqua-Form-Intelligence/backend)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.3-1B7F5A?style=for-the-badge&logo=springboot&logoColor=white)](./Aqua-Form-Intelligence/backend)
[![Python](https://img.shields.io/badge/Python-FastAPI-0E7490?style=for-the-badge&logo=python&logoColor=white)](./Aqua-Form-Intelligence/ai-engine)
[![React](https://img.shields.io/badge/React-TypeScript-1D4ED8?style=for-the-badge&logo=react&logoColor=white)](./Aqua-Form-Intelligence/frontend)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-164E63?style=for-the-badge&logo=postgresql&logoColor=white)](./Aqua-Form-Intelligence/database)
[![MQTT](https://img.shields.io/badge/MQTT-Mosquitto-6D28D9?style=for-the-badge&logo=eclipsemosquitto&logoColor=white)](./Aqua-Form-Intelligence/integrations/mqtt)
[![Docker](https://img.shields.io/badge/Docker-Compose-2563EB?style=for-the-badge&logo=docker&logoColor=white)](./Aqua-Form-Intelligence/docker-compose.yml)
[![License: MIT](https://img.shields.io/badge/License-MIT-14B8A6?style=for-the-badge)](./Aqua-Form-Intelligence/LICENSE)

**[Open the Technical Project Manual](./Aqua-Form-Intelligence/README.md)** · **[Docs](./Aqua-Form-Intelligence/docs/)** · **[Architecture](./Aqua-Form-Intelligence/docs/SYSTEM_ARCHITECTURE.md)** · **[API](./Aqua-Form-Intelligence/docs/API_DOCUMENTATION.md)**

</div>

---

## Why AQUA-FORM-INTELLIGENCE

Aquaculture teams need more than charts. They need a trustworthy operational view of ponds/tanks, water quality, feeding, growth, harvest, equipment, and risk signals. **AQUA-FORM-INTELLIGENCE** brings these workflows into one platform with IoT ingestion, an AI decision-support engine, and a modern operations dashboard.

> **Important:** AI outputs are decision-support only. Fish-image screening is **not a confirmed diagnosis**. Feeding recommendations require authorized personnel review before action.

## Problem Statement

Traditional farm monitoring is fragmented across manual logs, disconnected sensors, and delayed decisions. This creates blind spots in water quality, disease response, feed efficiency, equipment health, and harvest planning.

## Vision

Build a futuristic, practical water-intelligence platform that helps aquaculture operators move from reactive management to proactive, data-informed operations.

## Key Capabilities

| Area | What it delivers |
|---|---|
| Farm Operations | Farms, employees, ponds, tanks, species, stocking batches |
| Water Quality & IoT | MQTT telemetry ingestion, sensor registry, readings, threshold alerts, acknowledgement/resolution |
| Fish Health | Observations, image upload, treatment records, AI screening (advisory) |
| Feeding | Feed inventory, schedules, consumption logs, AI feed recommendation (review required) |
| Growth & Harvest | Growth samples, harvest records, production forecast, economics summary |
| Equipment | Equipment registry, telemetry, failure-risk scoring (advisory) |
| AI Engine | Anomaly detection, water forecast, growth/harvest prediction, feed/equipment/image endpoints |
| Security | JWT auth, RBAC, BCrypt passwords, device-token validation, audit logs |

## Technology Stack

| Layer | Technology | Responsibility |
|---|---|---|
| Frontend | React 18, TypeScript, Vite, Recharts, React Three Fiber | Dashboard, CRUD workflows, charts, 3D pond view |
| Backend | Java 21, Spring Boot 3.3, Spring Security, JPA, Flyway | REST API, auth/RBAC, business logic, validation, audit |
| AI Engine | Python, FastAPI, NumPy, pandas, OpenCV, Pillow | Advisory predictions and image screening |
| Database | PostgreSQL 16 | Operational data persistence |
| Cache/Realtime-ready | Redis 7 | Infrastructure for caching/realtime extension |
| IoT | Eclipse Mosquitto (MQTT) | Sensor/equipment telemetry ingestion |
| Simulator | Python + paho-mqtt | Realistic simulated telemetry (`simulated=true`) |
| Deployment | Docker, Docker Compose, Nginx | Local/containerized deployment |

## System Architecture

```mermaid
flowchart LR
  U[Operator / Manager] --> FE[React Dashboard]
  FE -->|REST + JWT| BE[Spring Boot API]
  SIM[Simulator / IoT Sensors] -->|MQTT aquafarm/telemetry/#| MQ[Mosquitto]
  MQ --> BE
  BE --> DB[(PostgreSQL)]
  BE --> RD[(Redis)]
  BE -->|Prediction requests| AI[FastAPI AI Engine]
  BE --> AUD[(Audit / Prediction History)]
  AI --> BE
```

## AI Decision-Support Workflow

```mermaid
flowchart TD
  A[Sensor / Batch / Image Input] --> B{Input Type}
  B -->|Water readings| C[Anomaly / Forecast]
  B -->|Growth history| D[Growth / Harvest]
  B -->|Batch + environment| E[Feed Recommendation]
  B -->|Equipment signals| F[Failure Risk]
  B -->|Fish image| G[Visual Risk Screen]
  C --> H[Confidence + Explanation + Disclaimer]
  D --> H
  E --> H
  F --> H
  G --> H
  H --> I[Human Review / Action]
```

## Application Preview

<div align="center">
  <img src="./Aqua-Form-Intelligence/assets/images/dashboard-preview.svg" alt="Aqua-Form-Intelligence dashboard preview" width="100%" />
</div>

## Repository Structure (Required)

```text
AQUA-FORM-INTELLIGENCE/
├── README.md                         # This landing page
└── Aqua-Form-Intelligence/           # Complete application
    ├── README.md                     # Technical manual
    ├── LICENSE
    ├── frontend/
    ├── backend/
    ├── ai-engine/
    ├── database/
    ├── data/
    ├── integrations/
    │   ├── mqtt/
    │   └── simulator/
    ├── docs/
    ├── assets/
    ├── tests/
    ├── scripts/
    └── docker-compose.yml
```

## Quick Start

```bash
git clone https://github.com/Njbalamani/AQUA-FORM-INTELLIGENCE.git
cd AQUA-FORM-INTELLIGENCE/Aqua-Form-Intelligence
cp .env.example .env
docker compose up --build -d
```

Open:
- Frontend: `http://localhost:5173`
- Backend API: `http://localhost:8080`
- AI Engine: `http://localhost:8001/health`

Demo login: `admin / Admin@123` (seeded for local/demo use).

## Documentation

- [Technical Manual](./Aqua-Form-Intelligence/README.md)
- [Project Overview](./Aqua-Form-Intelligence/docs/PROJECT_OVERVIEW.md)
- [System Architecture](./Aqua-Form-Intelligence/docs/SYSTEM_ARCHITECTURE.md)
- [API Documentation](./Aqua-Form-Intelligence/docs/API_DOCUMENTATION.md)
- [AI/ML Architecture](./Aqua-Form-Intelligence/docs/AI_ML_ARCHITECTURE.md)
- [Water Quality Monitoring](./Aqua-Form-Intelligence/docs/WATER_QUALITY_MONITORING.md)
- [Deployment](./Aqua-Form-Intelligence/docs/DEPLOYMENT.md)
- [Testing](./Aqua-Form-Intelligence/docs/TESTING.md)
- [Troubleshooting](./Aqua-Form-Intelligence/docs/TROUBLESHOOTING.md)

## Security & Responsible Use

- No real secrets committed; use `.env`.
- JWT + RBAC + BCrypt + MQTT device token hash checks.
- Audit logging for key actions and AI requests.
- Not a certified laboratory/regulatory/compliance system; outputs require human review.

## Roadmap

- [ ] Automated unit/integration test suites (JUnit + pytest + frontend tests)
- [ ] Real model training pipeline with labeled farm datasets
- [ ] Role-based UI controls per permission
- [ ] Production observability (metrics/tracing/alerts)
- [ ] TLS/mTLS hardening for MQTT and external APIs

## Author

**N J Bala Manikantan**  
GitHub: [https://github.com/Njbalamani](https://github.com/Njbalamani)

## License

MIT — see [Aqua-Form-Intelligence/LICENSE](./Aqua-Form-Intelligence/LICENSE).
