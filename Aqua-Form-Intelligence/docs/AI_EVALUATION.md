# AI Evaluation Report (Baseline / Demo)

## Models (v0.1.0-demo)
- Water anomaly: robust z-score over recent readings (per pond+metric).
- Water forecast: linear trend projection over recent window.
- Growth/harvest: average gain regression from growth samples.
- Feeding recommendation: biomass-percentage heuristic + temperature/DO adjustment.
- Equipment failure risk: rule-based scoring from runtime/vibration/temperature/status.
- Fish image screening: OpenCV/image-stat heuristic (spot/lesion/blur/darkness indicators).

## Metrics to collect before production
- Anomaly detection: precision/recall/F1 on labeled events, false-alert rate.
- Forecasting: MAE/RMSE/MAPE by horizon and metric.
- Growth/harvest: MAE/RMSE against measured outcomes.
- Feeding: feed conversion ratio (FCR), growth delta, over/under-feeding incidents.
- Equipment: precision/recall for failure/maintenance events, lead-time.
- Image model: per-class precision/recall/F1, calibration, confusion matrix; validate on farm-specific labeled images.

## Limitations
- Heuristic/demo models are not calibrated for all species/environments.
- Image model is not a diagnostic model.
- Outputs require human review and domain validation.

## Retraining Plan
- Persist labeled outcomes and sensor windows.
- Train per-farm/species models (time-series + CV).
- Version models (`model_version`), run offline eval before promotion, monitor drift.
