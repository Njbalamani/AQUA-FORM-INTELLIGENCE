# Testing

## Executed (actual)
| Check | Command | Result |
|---|---|---|
| Backend package | `mvn -DskipTests package` (Java 21) | PASS |
| Frontend build | `npm run build` | PASS |
| AI syntax | `python -m py_compile ai-engine/app/main.py` | PASS |
| Simulator syntax | `python -m py_compile integrations/simulator/simulator.py` | PASS |
| Compose config | `docker compose config` | PASS |

## Docker runtime E2E
Attempted: `docker compose up --build -d` (with non-conflicting ports).  
Result: not completed in this environment because Docker Desktop Linux engine became unavailable (`500 Internal Server Error` / engine pipe missing) during build.  
Action: rerun on a healthy Docker host.

## Manual E2E checklist (for healthy Docker)
1. Start stack and open frontend.
2. Login (`admin/Admin@123`).
3. Confirm simulator readings appear and `simulated=true`.
4. Confirm threshold alert generated; ack/resolve.
5. Upload observation image; confirm AI result labeled non-diagnosis.
6. Run feed/growth/harvest/equipment AI endpoints; confirm history/audit.

## Gaps
- No automated JUnit/pytest/frontend unit tests yet.
