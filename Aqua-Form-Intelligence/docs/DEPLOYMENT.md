# Deployment

## Docker (recommended)
```bash
cp .env.example .env
docker compose up --build -d
docker compose ps
```
Endpoints: frontend 5173, backend 8080, AI 8001, Postgres 5432, Redis 6379, MQTT 1883.

## Local
- Backend: `cd backend && mvn spring-boot:run`
- AI: `cd ai-engine && pip install -r requirements.txt && uvicorn app.main:app --port 8001`
- Frontend: `cd frontend && npm install && npm run dev`
- Simulator: `cd integrations/simulator && python simulator.py`

## Production notes
- Put frontend/backend behind HTTPS reverse proxy.
- Use managed Postgres/Redis, backups, secret manager.
- Disable/default-change demo credentials.
- Harden Mosquitto ACL/TLS and rotate device tokens.
