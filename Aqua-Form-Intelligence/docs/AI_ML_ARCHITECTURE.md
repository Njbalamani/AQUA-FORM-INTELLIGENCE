# AI / ML Architecture

## Service
FastAPI app (`ai-engine/app/main.py`, modelVersion `0.1.0-demo`).

## Implemented Models (baseline)
| Capability | Method | Output |
|---|---|---|
| Water anomaly | Robust z-score over recent readings | score, risk, recommendation |
| Water forecast | Linear trend projection | horizon values, confidence |
| Growth/harvest | Regression on growth samples | predicted weight/biomass/harvest date |
| Feeding recommendation | Biomass/rate heuristic + temp/DO/mortality adjustments | kg/day, reviewRequired |
| Equipment failure risk | Rule-based scoring | risk level/score, recommendation |
| Fish image screening | OpenCV/Pillow heuristics (blur/dark/red/edge) | status, confidence, disclaimer |

## Guardrails
- Decision-support only; no autonomous control.
- Fish image result is **not a confirmed diagnosis**.
- Feeding recommendation requires authorized personnel review.
- Confidence/explanation/disclaimer/modelVersion returned.

## Limitations
- Heuristics are not farm-calibrated production models.
- No labeled training pipeline/dataset in repo.
- Image screening can produce false positives/negatives.
