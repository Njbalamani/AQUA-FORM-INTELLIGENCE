# Security

## Implemented
- JWT stateless authentication.
- RBAC roles: ADMIN, FARM_MANAGER, TECHNICIAN, VIEWER.
- BCrypt password hashing.
- MQTT device token hash validation.
- CORS configured via env.
- Audit logging for key actions/AI requests.

## Configuration
- Secrets via environment variables (`.env.example`).
- No real secrets committed.
- Uploads stored locally; validate/limit in production.

## Recommendations
- Use strong JWT/DB/MQTT secrets and TLS.
- Restrict MQTT network exposure; prefer mTLS for devices.
- Add rate limiting, malware scanning for uploads, and centralized monitoring for production.

## Data/Claims
System handles operational farm data; no claim of regulatory certification, medical/veterinary diagnostic certainty, or laboratory-grade accuracy.
