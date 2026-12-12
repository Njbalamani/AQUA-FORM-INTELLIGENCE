# AquaFarm Intelligence ? API (Core)

Base URL: `http://localhost:8080`
Auth: `Authorization: Bearer <JWT>` (except `/api/auth/*`)

## Auth
- `POST /api/auth/register` `{username,password,fullName,role}`
- `POST /api/auth/login` `{username,password}` -> `{token,username,role,fullName}`
- `GET /api/auth/me`

## Farm Management
- `GET/POST /api/farms`, `PUT/DELETE /api/farms/{id}`
- `GET/POST/PUT/DELETE /api/employees`
- `GET/POST/PUT/DELETE /api/ponds` (`?farmId=`)
- `GET/POST/PUT/DELETE /api/tanks` (`?farmId=`)
- `GET/POST/PUT/DELETE /api/species`
- `GET/POST/PUT/DELETE /api/batches` (`?farmId=`)

## Water Quality / IoT
- `GET/POST /api/water-quality/sensors` (`?farmId=`) ? POST returns device token once
- `GET /api/water-quality/readings` (`?pondId=`)
- `GET /api/water-quality/alerts` (`?farmId=`)
- `POST /api/water-quality/alerts/{id}/ack`
- `POST /api/water-quality/alerts/{id}/resolve`

## Operations
- `GET/POST /api/observations` (`?batchId=`), `POST /api/observations/{id}/image` (multipart `file`)
- `GET/POST /api/growth` (`?batchId=`)
- `GET/POST /api/harvests` (`?batchId=`)
- `GET/POST /api/feeding/inventory` (`?farmId=`)
- `GET/POST /api/feeding/schedules` (`?batchId=`)
- `GET/POST /api/feeding/consumption` (`?batchId=`)
- `GET/POST/PUT/DELETE /api/equipment` (`?farmId=`)
- `GET /api/equipment/{id}/telemetry`
- `GET/POST /api/health-assessments` (`?batchId=`)
- `GET/POST /api/treatments` (`?batchId=`)
- `GET /api/forecasts?batchId=`
- `GET /api/economics/batch/{batchId}`
- `GET /api/dashboard/summary?farmId=`

## AI (advisory)
- `POST /api/ai/water-quality/anomaly` `{pondId}`
- `POST /api/ai/water-quality/forecast` `{pondId,metric,horizonHours}`
- `POST /api/ai/growth/predict` `{batchId,horizonDays}`
- `POST /api/ai/harvest/predict` `{batchId}`
- `POST /api/ai/feeding/recommend` `{batchId}` *(review required)*
- `POST /api/ai/equipment/failure-risk` `{equipmentId,onHours,vibration,temperature}`
- `POST /api/ai/fish-health/classify` multipart (`batchId`,`file`) *(not diagnosis)*
- `GET /api/ai/history`
- `GET /api/audit`
