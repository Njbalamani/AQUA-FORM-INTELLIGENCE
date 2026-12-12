# API Documentation

Base URL: `http://localhost:8080`  
Auth: JWT `Authorization: Bearer <token>` (except auth login/register).

## Auth
- `POST /api/auth/register` - create user.
- `POST /api/auth/login` - returns token + role.
- `GET /api/auth/me` - current user.

## Farm Management
- `/api/farms`, `/api/employees`, `/api/ponds`, `/api/tanks`, `/api/species`, `/api/batches` (CRUD/list; some list by farmId).

## Water Quality / IoT
- `GET/POST /api/water-quality/sensors`
- `GET /api/water-quality/readings?pondId=`
- `GET /api/water-quality/alerts?farmId=`
- `POST /api/water-quality/alerts/{id}/ack|resolve`

## Operations
- `/api/observations` (+ image upload), `/api/growth`, `/api/harvests`
- `/api/feeding/inventory|schedules|consumption`
- `/api/equipment` + `/api/equipment/{id}/telemetry`
- `/api/health-assessments`, `/api/treatments`, `/api/forecasts`, `/api/economics/batch/{batchId}`
- `/api/dashboard/summary`

## AI (advisory)
- `POST /api/ai/water-quality/anomaly|forecast`
- `POST /api/ai/growth/predict`, `/api/ai/harvest/predict`, `/api/ai/feeding/recommend`
- `POST /api/ai/equipment/failure-risk`
- `POST /api/ai/fish-health/classify` (multipart image) - screening only, not diagnosis
- `GET /api/ai/history`, `GET /api/audit`

Errors: JSON error responses with HTTP status (400/401/403/404/500).
