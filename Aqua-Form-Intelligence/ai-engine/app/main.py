from fastapi import FastAPI, UploadFile, File, Form
from fastapi.middleware.cors import CORSMiddleware
from pydantic import BaseModel
from typing import List, Optional, Dict, Any
from datetime import datetime, timedelta, timezone
import math, io, os
import numpy as np
import pandas as pd
from PIL import Image
import cv2

MODEL_VERSION = "0.1.0-demo"
DISCLAIMER = "AI outputs are decision-support only and are not a confirmed diagnosis or autonomous operational command. Feeding recommendations require authorized personnel review."

app = FastAPI(title="AquaFarm Intelligence AI Service", version=MODEL_VERSION)
app.add_middleware(CORSMiddleware, allow_origins=["*"], allow_credentials=True, allow_methods=["*"], allow_headers=["*"])

class Reading(BaseModel):
    recordedAt: Optional[str] = None
    metric: str
    value: float

class AnomalyReq(BaseModel):
    pondId: Optional[str] = None
    readings: List[Reading] = []

class ForecastReq(BaseModel):
    pondId: Optional[str] = None
    metric: str = "temperature"
    horizonHours: int = 24
    readings: List[Reading] = []

class GrowthReq(BaseModel):
    batchId: Optional[str] = None
    horizonDays: int = 30
    history: List[Dict[str, Any]] = []
    currentQuantity: Optional[int] = None

class HarvestReq(BaseModel):
    batchId: Optional[str] = None
    targetWeightG: float = 500
    history: List[Dict[str, Any]] = []
    currentQuantity: Optional[int] = None

class FeedReq(BaseModel):
    batchId: Optional[str] = None
    biomassKg: Optional[float] = None
    waterTempC: Optional[float] = None
    dissolvedOxygenMgL: Optional[float] = None
    recentMortality: int = 0
    species: Optional[str] = None

class EquipReq(BaseModel):
    equipmentId: Optional[str] = None
    onHours: float = 0
    vibration: float = 0
    temperature: float = 0
    status: str = "ACTIVE"


def _df(readings: List[Reading], metric: str):
    rows = [{"ts": r.recordedAt or datetime.now(timezone.utc).isoformat(), "value": r.value} for r in readings if r.metric == metric]
    if not rows:
        return pd.DataFrame(columns=["ts","value"])
    df = pd.DataFrame(rows)
    df["ts"] = pd.to_datetime(df["ts"], errors="coerce")
    df = df.dropna().sort_values("ts")
    return df

@app.get("/health")
def health():
    return {"status":"ok","modelVersion":MODEL_VERSION,"time":datetime.now(timezone.utc).isoformat()}

@app.get("/model-card")
def model_card():
    return {
        "modelVersion": MODEL_VERSION,
        "models": {
            "water_anomaly": "Robust z-score anomaly detection over recent sensor window",
            "water_forecast": "Linear trend forecast with clamp/uncertainty heuristic",
            "growth_harvest": "Linear growth regression from sample history",
            "feeding": "Rule-based biomass/feed-rate heuristic with environmental adjustments",
            "equipment_failure": "Rule-based risk scoring from runtime/vibration/temperature/status",
            "fish_image": "OpenCV heuristic image-quality/spot/lesion indicator (screening only)"
        },
        "disclaimer": DISCLAIMER,
        "limitations": [
            "Not a substitute for laboratory tests, veterinarian diagnosis, or operator judgment.",
            "Performance depends on sensor quality, calibration, and representative historical data.",
            "Image model is a visual anomaly screen only and may produce false positives/negatives."
        ]
    }

@app.post("/predict/water-quality/anomaly")
def anomaly(req: AnomalyReq):
    if not req.readings:
        return {"anomalyScore":0.0,"riskLevel":"LOW","explanation":"No readings supplied.","recommendation":"Collect sensor readings before analysis.","modelVersion":MODEL_VERSION,"disclaimer":DISCLAIMER}
    latest = req.readings[-1]
    vals = np.array([r.value for r in req.readings if r.metric==latest.metric], dtype=float)
    if len(vals) < 5:
        score = 0.1
    else:
        med = np.median(vals)
        mad = np.median(np.abs(vals-med)) or 1e-6
        rz = 0.6745 * (latest.value-med) / mad
        score = float(min(1.0, abs(rz)/6.0))
    risk = "HIGH" if score>0.75 else "MEDIUM" if score>0.4 else "LOW"
    rec = "Inspect sensor calibration and pond conditions." if risk!="LOW" else "No anomaly detected; continue monitoring."
    return {"anomalyScore":round(score,3),"riskLevel":risk,"metric":latest.metric,"latestValue":latest.value,
            "explanation":f"Robust z-score based anomaly score computed from {len(vals)} recent {latest.metric} readings.","recommendation":rec,
            "modelVersion":MODEL_VERSION,"disclaimer":DISCLAIMER}

@app.post("/predict/water-quality/forecast")
def forecast(req: ForecastReq):
    df = _df(req.readings, req.metric)
    if len(df) < 3:
        base = float(df["value"].iloc[-1]) if len(df) else 0.0
        preds = [{"timestamp": (datetime.now(timezone.utc)+timedelta(hours=h)).isoformat(), "value": base} for h in range(1, req.horizonHours+1)]
        return {"metric":req.metric,"horizonHours":req.horizonHours,"predictedValues":preds,"confidence":0.35,"direction":"stable","explanation":"Insufficient history; holding last value.","modelVersion":MODEL_VERSION,"disclaimer":DISCLAIMER}
    df["t"] = (df["ts"] - df["ts"].min()).dt.total_seconds()/3600.0
    x=df["t"].to_numpy(); y=df["value"].to_numpy()
    slope, intercept = np.polyfit(x,y,1)
    last_t = float(x.max()); last_v=float(y[-1])
    preds=[]
    for h in range(1, req.horizonHours+1):
        v = float(intercept + slope*(last_t+h))
        preds.append({"timestamp": (df["ts"].max()+timedelta(hours=h)).isoformat(), "value": round(v,4)})
    direction = "rising" if slope>0.01 else "falling" if slope<-0.01 else "stable"
    conf = float(max(0.4, min(0.9, 0.5 + min(len(df),100)/200)))
    return {"metric":req.metric,"horizonHours":req.horizonHours,"predictedValues":preds,"confidence":round(conf,2),"direction":direction,
            "explanation":f"Linear trend model fit over {len(df)} points (slope={slope:.4f} per hour).","modelVersion":MODEL_VERSION,"disclaimer":DISCLAIMER}

@app.post("/predict/growth")
def growth(req: GrowthReq):
    hist = [h for h in req.history if h.get('averageWeightG') is not None]
    if len(hist) < 2:
        latest = float(hist[-1]['averageWeightG']) if hist else 0.0
        qty = req.currentQuantity or 0
        biomass = round((latest*qty)/1000.0,3) if latest and qty else None
        return {"predictedWeightG":latest,"predictedBiomassKg":biomass,"confidence":0.3,"explanation":"Insufficient growth samples; returning latest known value.","modelVersion":MODEL_VERSION,"disclaimer":DISCLAIMER}
    df=pd.DataFrame(hist); df['ts']=pd.to_datetime(df['measuredAt'], errors='coerce'); df=df.dropna().sort_values('ts')
    df['day']=(df['ts']-df['ts'].min()).dt.total_seconds()/86400.0
    slope, intercept = np.polyfit(df['day'].astype(float), df['averageWeightG'].astype(float), 1)
    last_day=float(df['day'].max()); pred=float(intercept+slope*(last_day+req.horizonDays))
    qty=req.currentQuantity or 0
    biomass=round((pred*qty)/1000.0,3) if qty else None
    conf=float(max(0.4,min(0.9,0.45+min(len(df),30)/60)))
    return {"predictedWeightG":round(max(pred,0),2),"predictedBiomassKg":biomass,"horizonDays":req.horizonDays,"confidence":round(conf,2),
            "explanation":f"Linear growth regression over {len(df)} samples (gain {slope:.2f} g/day).","modelVersion":MODEL_VERSION,"disclaimer":DISCLAIMER}

@app.post("/predict/harvest")
def harvest(req: HarvestReq):
    hist=[h for h in req.history if h.get('averageWeightG') is not None]
    if len(hist) < 2:
        return {"predictedHarvestDate":None,"predictedYieldKg":None,"confidence":0.25,"explanation":"Insufficient growth samples for harvest prediction.","modelVersion":MODEL_VERSION,"disclaimer":DISCLAIMER}
    df=pd.DataFrame(hist); df['ts']=pd.to_datetime(df['measuredAt'], errors='coerce'); df=df.dropna().sort_values('ts')
    df['day']=(df['ts']-df['ts'].min()).dt.total_seconds()/86400.0
    slope, intercept = np.polyfit(df['day'].astype(float), df['averageWeightG'].astype(float), 1)
    last_day=float(df['day'].max()); last_w=float(df['averageWeightG'].iloc[-1])
    days_to_target = 0 if last_w>=req.targetWeightG or slope<=0 else (req.targetWeightG-last_w)/slope
    pred_date=(df['ts'].max()+timedelta(days=float(days_to_target))).isoformat()
    qty=req.currentQuantity or 0
    yield_kg=round((req.targetWeightG*qty)/1000.0,3) if qty else None
    conf=float(max(0.35,min(0.85,0.4+min(len(df),30)/70)))
    return {"predictedHarvestDate":pred_date,"predictedYieldKg":yield_kg,"targetWeightG":req.targetWeightG,"readiness":"READY" if last_w>=req.targetWeightG else "NOT_READY",
            "confidence":round(conf,2),"explanation":f"Projected using average gain {slope:.2f} g/day from {len(df)} samples.","modelVersion":MODEL_VERSION,"disclaimer":DISCLAIMER}

@app.post("/predict/feeding")
def feeding(req: FeedReq):
    biomass = req.biomassKg or 0.0
    base_pct = 0.03 # 3% biomass/day baseline
    if req.waterTempC is not None:
        if req.waterTempC < 22 or req.waterTempC > 32: base_pct *= 0.75
        if 26 <= req.waterTempC <= 30: base_pct *= 1.05
    if req.dissolvedOxygenMgL is not None and req.dissolvedOxygenMgL < 4.5: base_pct *= 0.7
    if req.recentMortality > 5: base_pct *= 0.8
    rec = biomass * base_pct
    return {"recommendedKgPerDay":round(max(rec,0),3),"feedingRatePct":round(base_pct*100,2),"confidence":0.7,
            "notes":"Adjust based on observed appetite, water quality, and veterinarian/manager guidance. Do not auto-apply without review.",
            "reviewRequired":True,"modelVersion":MODEL_VERSION,"disclaimer":DISCLAIMER}

@app.post("/predict/equipment-failure")
def equipment(req: EquipReq):
    score=0.1
    if req.onHours>2000: score+=0.25
    if req.onHours>5000: score+=0.2
    if req.vibration>3.5: score+=0.25
    if req.temperature>60: score+=0.2
    if req.status.upper() in ["FAULT","OFFLINE"]: score+=0.2
    score=min(0.99,score)
    level="HIGH" if score>0.7 else "MEDIUM" if score>0.4 else "LOW"
    rec = "Schedule preventive maintenance and inspect components." if level!="LOW" else "Normal operating risk."
    return {"failureRiskScore":round(score,3),"failureRiskLevel":level,"confidence":0.68,
            "explanation":"Rule-based score using runtime hours, vibration, temperature, and status.","recommendation":rec,
            "modelVersion":MODEL_VERSION,"disclaimer":DISCLAIMER}

@app.post("/predict/fish-health-image")
async def fish_health_image(file: UploadFile = File(...), batchId: Optional[str] = Form(None)):
    content = await file.read()
    img = Image.open(io.BytesIO(content)).convert('RGB')
    arr = np.array(img)
    gray = cv2.cvtColor(arr, cv2.COLOR_RGB2GRAY)
    blur = cv2.Laplacian(gray, cv2.CV_64F).var()
    hsv = cv2.cvtColor(arr, cv2.COLOR_RGB2HSV)
    # heuristic: dark/lesion-like spots and redness
    dark_ratio = float((gray < 45).mean())
    red1 = cv2.inRange(hsv, (0,40,30), (12,255,255))
    red2 = cv2.inRange(hsv, (170,40,30), (180,255,255))
    red_ratio = float(((red1>0)|(red2>0)).mean())
    edges = cv2.Canny(gray, 60, 160)
    edge_ratio = float((edges>0).mean())
    score = min(0.99, 0.15 + dark_ratio*1.2 + red_ratio*1.5 + max(0,0.05-edge_ratio)*0.5 + (0.1 if blur<40 else 0))
    if blur < 20:
        label = "INCONCLUSIVE"
        condition = "Image too blurry for reliable screening"
        rec = "Retake image in good lighting and focus; consult farm health staff."
        conf = 0.35
    elif score > 0.55:
        label = "POSSIBLE_DISEASE_RISK"
        condition = "Possible skin lesion/discoloration pattern"
        rec = "Isolate affected fish if needed and seek veterinarian/lab confirmation."
        conf = min(0.85, 0.45 + score/2)
    elif score > 0.35:
        label = "LOW_RISK"
        condition = "Mild visual anomaly"
        rec = "Monitor fish and re-capture image; verify with observation records."
        conf = 0.55
    else:
        label = "HEALTHY_APPEARANCE"
        condition = "No strong visual anomaly detected"
        rec = "Continue routine monitoring."
        conf = 0.6
    return {"status":label,"apparentCondition":condition,"confidence":round(float(conf),2),"riskScore":round(float(score),3),
            "imageQuality":{"blurVariance":round(float(blur),2),"usable":blur>=20},
            "modelVersion":MODEL_VERSION,
            "disclaimer":DISCLAIMER + " This image result is not a confirmed diagnosis.",
            "recommendation":rec,
            "explanation":f"Heuristic screening using blur={blur:.1f}, dark_ratio={dark_ratio:.3f}, red_ratio={red_ratio:.3f}, edge_ratio={edge_ratio:.3f}."}
