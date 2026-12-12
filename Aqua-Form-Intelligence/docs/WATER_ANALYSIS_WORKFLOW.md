# Water Analysis Workflow

```mermaid
flowchart TD
  A[Sensor/Simulator MQTT payload] --> B[MQTT Broker]
  B --> C[Backend MQTT Ingest]
  C --> D{Token valid?}
  D -- No --> E[Reject + log]
  D -- Yes --> F[Persist reading]
  F --> G[Threshold check]
  G --> H[Create/Update alert]
  F --> I[Dashboard/API]
  I --> J[AI anomaly/forecast request]
  J --> K[Advisory result + confidence]
```

## Steps
1. Telemetry arrives on MQTT topic.
2. Backend validates device identity/token and parses payload.
3. Reading stored with timestamp/source/simulated flag.
4. Threshold rules evaluate risk and generate alerts.
5. User reviews dashboard/alerts and may request AI analysis.
6. AI returns advisory output for human decision.
