import { useEffect, useState } from "react";
import { listFarms, listPonds, listSensors, listReadings, listAlerts, ackAlert, resolveAlert, aiAnomaly, aiForecast } from "../api";
import { LineChart, Line, XAxis, YAxis, Tooltip, ResponsiveContainer, CartesianGrid } from "recharts";
export default function WaterPage(){
  const [farms,setFarms]=useState<any[]>([]); const [ponds,setPonds]=useState<any[]>([]); const [sensors,setSensors]=useState<any[]>([]);
  const [readings,setReadings]=useState<any[]>([]); const [alerts,setAlerts]=useState<any[]>([]); const [farmId,setFarmId]=useState(""); const [pondId,setPondId]=useState("");
  const [anomaly,setAnomaly]=useState<any>(null); const [forecast,setForecast]=useState<any>(null);
  async function load(fid?:string,pid?:string){ const fs=await listFarms(); setFarms(fs); const useFarm=fid||fs[0]?.id||""; setFarmId(useFarm);
    const ps=await listPonds(useFarm); setPonds(ps); const usePond=pid||ps[0]?.id||""; setPondId(usePond);
    setSensors(await listSensors(useFarm)); setReadings(await listReadings(usePond)); setAlerts(await listAlerts(useFarm)); }
  useEffect(()=>{ load().catch(console.error); },[]);
  useEffect(()=>{ if(farmId) { listPonds(farmId).then(setPonds); listSensors(farmId).then(setSensors); listAlerts(farmId).then(setAlerts);} },[farmId]);
  useEffect(()=>{ if(pondId) listReadings(pondId).then(setReadings); },[pondId]);
  const chart = readings.slice().reverse().filter((r:any)=>['temperature','ph','dissolved_oxygen'].includes(r.metric)).slice(-60)
    .reduce((acc:any[],r:any)=>{ const t=new Date(r.recordedAt).toLocaleTimeString(); const f=acc.find(x=>x.time===t)||{time:t}; f[r.metric]=r.value; if(!acc.includes(f)) acc.push(f); return acc;},[]);
  async function runAI(){ if(!pondId) return; setAnomaly(await aiAnomaly({pondId})); setForecast(await aiForecast({pondId,metric:'temperature',horizonHours:12})); }
  return <div>
    <div className="topbar"><div><h2>Water Quality & IoT</h2><div className="sub">MQTT sensor ingestion, water-quality monitoring, alerts, and AI prediction.</div></div>
      <div className="actions"><select className="btn secondary" value={farmId} onChange={e=>setFarmId(e.target.value)}>{farms.map(f=><option key={f.id} value={f.id}>{f.name}</option>)}</select>
      <select className="btn secondary" value={pondId} onChange={e=>setPondId(e.target.value)}>{ponds.map(p=><option key={p.id} value={p.id}>{p.name}</option>)}</select><button className="btn" onClick={runAI}>Run AI Analysis</button></div></div>
    <div className="grid cards">
      {[['Sensors',sensors.length],['Readings',readings.length],['Open alerts',alerts.filter((a:any)=>a.status==='OPEN').length],['Simulated sensors',sensors.filter((s:any)=>s.simulated).length],['Selected pond',ponds.find(p=>p.id===pondId)?.name||'-'],['MQTT topic','aquafarm/telemetry/#']].map(([l,v])=>(<div className="card" key={String(l)}><div className="label">{l}</div><div className="value" style={{fontSize: typeof v==='number'?28:16}}>{v as any}</div></div>))}
    </div>
    <div className="grid two">
      <div className="panel"><h3>Water Quality Trends</h3><div style={{height:300}}><ResponsiveContainer width="100%" height="100%"><LineChart data={chart}><CartesianGrid stroke="#1f4357" strokeDasharray="3 3"/><XAxis dataKey="time" stroke="#9ec2d6"/><YAxis stroke="#9ec2d6"/><Tooltip/><Line type="monotone" dataKey="temperature" stroke="#39d0c5" dot={false}/><Line type="monotone" dataKey="ph" stroke="#4db7ff" dot={false}/><Line type="monotone" dataKey="dissolved_oxygen" stroke="#67d99a" dot={false}/></LineChart></ResponsiveContainer></div></div>
      <div className="panel"><h3>AI Result (advisory)</h3>
        {!anomaly && <div className="muted">Run AI analysis to see anomaly and forecast outputs.</div>}
        {anomaly && <div className="stack"><div className="pill">Anomaly score: <b>{anomaly.anomalyScore}</b> ({anomaly.riskLevel})</div><div className="small muted">{anomaly.recommendation}</div></div>}
        {forecast && <div style={{marginTop:12}} className="stack"><div className="pill">Forecast ({forecast.metric}): {forecast.direction}, confidence {forecast.confidence}</div><div className="small muted">{forecast.explanation}</div></div>}
      </div>
    </div>
    <div className="grid two" style={{marginTop:16}}>
      <div className="panel"><h3>Alerts</h3><table className="table"><thead><tr><th>Metric</th><th>Value</th><th>Severity</th><th>Status</th><th>Action</th></tr></thead><tbody>
        {alerts.slice(0,8).map((a:any)=><tr key={a.id}><td>{a.metric}</td><td>{a.readingValue}</td><td><span className={`badge ${a.severity==='HIGH'||a.severity==='CRITICAL'?'danger':'warn'}`}>{a.severity}</span></td><td>{a.status}</td><td>{a.status==='OPEN' && <button className="btn secondary" onClick={async()=>{await ackAlert(a.id); setAlerts(await listAlerts(farmId));}}>Ack</button>} {a.status!=='RESOLVED' && <button className="btn secondary" onClick={async()=>{await resolveAlert(a.id); setAlerts(await listAlerts(farmId));}}>Resolve</button>}</td></tr>)}
      </tbody></table></div>
      <div className="panel"><h3>Registered Sensors</h3><table className="table"><thead><tr><th>Device</th><th>Type</th><th>Status</th><th>Last seen</th></tr></thead><tbody>
        {sensors.map((s:any)=><tr key={s.id}><td>{s.deviceId}</td><td>{s.sensorType}{s.simulated?' (sim)':''}</td><td><span className={`badge ${s.status==='ACTIVE'?'ok':'warn'}`}>{s.status}</span></td><td className="small muted">{s.lastSeenAt?new Date(s.lastSeenAt).toLocaleString():'never'}</td></tr>)}
      </tbody></table></div>
    </div>
  </div>;
}
