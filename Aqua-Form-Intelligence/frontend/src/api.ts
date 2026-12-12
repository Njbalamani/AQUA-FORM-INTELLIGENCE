const API_BASE = import.meta.env.VITE_API_BASE || "http://localhost:8080";

export function getToken() { return localStorage.getItem("af_token"); }
export function setToken(t: string) { localStorage.setItem("af_token", t); }
export function clearToken() { localStorage.removeItem("af_token"); localStorage.removeItem("af_user"); }
export function getUser() { try { return JSON.parse(localStorage.getItem("af_user")||"null"); } catch { return null; } }
export function setUser(u:any){ localStorage.setItem("af_user", JSON.stringify(u)); }

export async function api(path: string, opts: RequestInit = {}) {
  const token = getToken();
  const headers: any = { ...(opts.headers||{}) };
  if (!(opts.body instanceof FormData)) headers["Content-Type"] = headers["Content-Type"] || "application/json";
  if (token) headers["Authorization"] = `Bearer ${token}`;
  const res = await fetch(`${API_BASE}${path}`, { ...opts, headers });
  if (!res.ok) {
    let msg = `HTTP ${res.status}`;
    try { const j = await res.json(); msg = j.detail || j.error || msg; } catch {}
    throw new Error(msg);
  }
  const ct = res.headers.get("content-type")||"";
  return ct.includes("application/json") ? res.json() : res.text();
}

export const login = (username:string,password:string)=>api("/api/auth/login",{method:"POST",body:JSON.stringify({username,password})});
export const register = (payload:any)=>api("/api/auth/register",{method:"POST",body:JSON.stringify(payload)});
export const getDashboard = (farmId?:string)=>api(`/api/dashboard/summary${farmId?`?farmId=${farmId}`:""}`);
export const listFarms = ()=>api("/api/farms");
export const listPonds = (farmId?:string)=>api(`/api/ponds${farmId?`?farmId=${farmId}`:""}`);
export const listTanks = (farmId?:string)=>api(`/api/tanks${farmId?`?farmId=${farmId}`:""}`);
export const listBatches = (farmId?:string)=>api(`/api/batches${farmId?`?farmId=${farmId}`:""}`);
export const listSensors = (farmId?:string)=>api(`/api/water-quality/sensors${farmId?`?farmId=${farmId}`:""}`);
export const listReadings = (pondId?:string)=>api(`/api/water-quality/readings${pondId?`?pondId=${pondId}`:""}`);
export const listAlerts = (farmId?:string)=>api(`/api/water-quality/alerts${farmId?`?farmId=${farmId}`:""}`);
export const ackAlert = (id:string)=>api(`/api/water-quality/alerts/${id}/ack`,{method:"POST"});
export const resolveAlert = (id:string)=>api(`/api/water-quality/alerts/${id}/resolve`,{method:"POST"});
export const listGrowth = (batchId:string)=>api(`/api/growth?batchId=${batchId}`);
export const addGrowth = (payload:any)=>api("/api/growth",{method:"POST",body:JSON.stringify(payload)});
export const listHarvests = (batchId:string)=>api(`/api/harvests?batchId=${batchId}`);
export const addHarvest = (payload:any)=>api("/api/harvests",{method:"POST",body:JSON.stringify(payload)});
export const listInventory = (farmId:string)=>api(`/api/feeding/inventory?farmId=${farmId}`);
export const listSchedules = (batchId:string)=>api(`/api/feeding/schedules?batchId=${batchId}`);
export const listConsumption = (batchId:string)=>api(`/api/feeding/consumption?batchId=${batchId}`);
export const addConsumption = (payload:any)=>api("/api/feeding/consumption",{method:"POST",body:JSON.stringify(payload)});
export const listEquipment = (farmId?:string)=>api(`/api/equipment${farmId?`?farmId=${farmId}`:""}`);
export const listEquipmentTelemetry = (id:string)=>api(`/api/equipment/${id}/telemetry`);
export const listObservations = (batchId:string)=>api(`/api/observations?batchId=${batchId}`);
export const addObservation = (payload:any)=>api("/api/observations",{method:"POST",body:JSON.stringify(payload)});
export const uploadObservationImage = (id:string,file:File)=>{ const fd=new FormData(); fd.append("file",file); return api(`/api/observations/${id}/image`,{method:"POST",body:fd}); };
export const listAssessments = (batchId:string)=>api(`/api/health-assessments?batchId=${batchId}`);
export const addTreatment = (payload:any)=>api("/api/treatments",{method:"POST",body:JSON.stringify(payload)});
export const listTreatments = (batchId:string)=>api(`/api/treatments?batchId=${batchId}`);
export const aiForecast = (payload:any)=>api("/api/ai/water-quality/forecast",{method:"POST",body:JSON.stringify(payload)});
export const aiAnomaly = (payload:any)=>api("/api/ai/water-quality/anomaly",{method:"POST",body:JSON.stringify(payload)});
export const aiGrowth = (payload:any)=>api("/api/ai/growth/predict",{method:"POST",body:JSON.stringify(payload)});
export const aiHarvest = (payload:any)=>api("/api/ai/harvest/predict",{method:"POST",body:JSON.stringify(payload)});
export const aiFeeding = (payload:any)=>api("/api/ai/feeding/recommend",{method:"POST",body:JSON.stringify(payload)});
export const aiEquipRisk = (payload:any)=>api("/api/ai/equipment/failure-risk",{method:"POST",body:JSON.stringify(payload)});
export const aiFishImage = (batchId:string,file:File)=>{ const fd=new FormData(); fd.append("file",file); fd.append("batchId",batchId); return api("/api/ai/fish-health/classify",{method:"POST",body:fd}); };
export const getEconomics = (batchId:string)=>api(`/api/economics/batch/${batchId}`);
export const getAiHistory = ()=>api("/api/ai/history");
export const getAudit = ()=>api("/api/audit");
