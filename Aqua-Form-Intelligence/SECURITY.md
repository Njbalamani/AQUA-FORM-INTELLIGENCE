# Security

## Reporting
Report vulnerabilities privately to the maintainer via GitHub: https://github.com/Njbalamani

## Implemented controls
- JWT authentication + role-based access control (ADMIN/FARM_MANAGER/TECHNICIAN/VIEWER).
- BCrypt password hashing.
- Environment-variable based secrets (`.env.example`, no real secrets committed).
- MQTT device token hash validation for telemetry ingestion.
- Audit logging for key actions and AI requests.
- Input validation via API DTOs/JPA constraints and server-side checks.

## Notes
- This project provides operational decision support. It does not claim regulatory/compliance certification or laboratory/diagnostic accuracy.
- Review deployment hardening (TLS, network isolation, secret rotation, backups) before production use.
