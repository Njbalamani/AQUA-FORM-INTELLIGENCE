import { useEffect, useState } from "react";
import { getDashboard, listFarms, listAlerts, listReadings } from "../api";
import { LineChart, Line, XAxis, YAxis, Tooltip, ResponsiveContainer, CartesianGrid } from "recharts";
import PondScene from "../components/PondScene";

export default function DashboardPage(){
  const [summary,setSummary]=useState<any>({});
  const [farms,setFarms]=useState<any[]>([]);
  const [alerts,setAlerts]=useState<any[]>([]);
  const [readings,setReadings]=useState<any[]>([]);
  const [farmId,setFarmId]=useState<string>("");
  useEffect(()=>{ (async()=>{
    const fs=await listFarms(); setFarms(fs); const fid=fs[0]?.id||""; setFarmId(fid);
    setSummary(await getDashboard(fid||undefined));
    setAlerts(await listAlerts(fid||undefined));
    setReadings(await listReadings());
  })().catch(console.error); },[]);
  useEffect(()=>{ if(!farmId) return; getDashboard(farmId).then(setSummary); listAlerts(farmId).then(setAlerts); },[farmId]);
  const chart = readings.slice().reverse().filter((r:any)=>r.metric==='temperature').slice(-20).map((r:any)=>({time:new Date(r.recordedAt).toLocaleTimeString(), value:r.value}));
  return <div>
    <div className="topbar"><div><h2>Farm Overview</h2><div className="sub">Real-time aquaculture operations, water quality, and AI decision support.</div></div>
      <div className="actions"><select className="btn secondary" value={farmId} onChange={e=>setFarmId(e.target.value)}>{farms.map(f=><option key={f.id} value={f.id}>{f.name}</option>)}</select></div></div>
    <div className="grid cards">
      {[ ["Active batches",summary.activeBatches],["Open alerts",summary.openAlerts],["Sensors",summary.sensors],["Offline sensors",summary.offlineSensors],["Equipment",summary.equipment],["Est. margin", summary.estimatedMargin!=null?`$${Number(summary.estimatedMargin).toFixed(0)}`:"-"] ].map(([l,v])=>(
        <div className="card" key={String(l)}><div className="label">{l}</div><div className="value">{v ?? "-"}</div><div className="hint">Live from backend API</div></div>
      ))}
    </div>
    <div className="grid two">
      <div className="panel"><h3>Temperature trend (recent readings)</h3>
        <div style={{height:280}}>
          <ResponsiveContainer width="100%" height="100%"><LineChart data={chart}><CartesianGrid stroke="#1f4357" strokeDasharray="3 3"/><XAxis dataKey="time" stroke="#9ec2d6"/><YAxis stroke="#9ec2d6"/><Tooltip/><Line type="monotone" dataKey="value" stroke="#39d0c5" dot={false}/></LineChart></ResponsiveContainer>
        </div>
      </div>
      <div className="panel"><h3>3D Pond View (interactive)</h3><PondScene alerts={summary.openAlerts||0} /></div>
    </div>
    <div className="grid two" style={{marginTop:16}}>
      <div className="panel"><h3>Recent Water Quality Alerts</h3>
        <table className="table"><thead><tr><th>Metric</th><th>Severity</th><th>Message</th><th>Status</th></tr></thead><tbody>
          {alerts.slice(0,6).map((a:any)=><tr key={a.id}><td>{a.metric}</td><td><span className={`badge ${a.severity==='CRITICAL'||a.severity==='HIGH'?'danger':a.severity==='MEDIUM'?'warn':'info'}`}>{a.severity}</span></td><td className="small">{a.message}</td><td><span className={`badge ${a.status==='OPEN'?'warn':'ok'}`}>{a.status}</span></td></tr>)}
          {alerts.length===0 && <tr><td colSpan={4} className="muted">No alerts yet. Start simulator to ingest telemetry.</td></tr>}
        </tbody></table>
      </div>
      <div className="panel"><h3>Operations Notes</h3>
        <div className="stack">
          <div className="pill">MQTT ingestion: topic <code>aquafarm/telemetry/#</code></div>
          <div className="pill">Simulator labels data as <b>simulated=true</b></div>
          <div className="pill">AI recommendations require farm personnel review</div>
          <div className="pill">Fish image AI is a screening indicator, not diagnosis</div>
        </div>
      </div>
    </div>
  </div>;
}
