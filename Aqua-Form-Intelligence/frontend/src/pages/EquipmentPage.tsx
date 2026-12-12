import { useEffect, useState } from "react";
import { listFarms, listEquipment, listEquipmentTelemetry, aiEquipRisk } from "../api";
export default function EquipmentPage(){
  const [farms,setFarms]=useState<any[]>([]); const [farmId,setFarmId]=useState(""); const [items,setItems]=useState<any[]>([]); const [selected,setSelected]=useState<any>(null); const [telemetry,setTelemetry]=useState<any[]>([]); const [risk,setRisk]=useState<any>(null);
  async function load(){ const fs=await listFarms(); setFarms(fs); const fid=fs[0]?.id||""; setFarmId(fid); const eq=await listEquipment(fid); setItems(eq); if(eq[0]) select(eq[0]); }
  async function select(eq:any){ setSelected(eq); setTelemetry(await listEquipmentTelemetry(eq.id)); setRisk(null); }
  useEffect(()=>{ load().catch(console.error); },[]);
  useEffect(()=>{ if(farmId) listEquipment(farmId).then(async eq=>{ setItems(eq); if(eq[0]){ setSelected(eq[0]); setTelemetry(await listEquipmentTelemetry(eq[0].id)); } }); },[farmId]);
  async function runRisk(){ if(!selected) return; const onHours = (Date.now() - new Date(selected.installedAt || Date.now()-86400000*30).getTime())/3600000; setRisk(await aiEquipRisk({equipmentId:selected.id, onHours, vibration:selected.status==='MAINTENANCE'?4.2:2.1, temperature: selected.type==='AERATOR'?42:30})); }
  return <div>
    <div className="topbar"><div><h2>Equipment & Operations</h2><div className="sub">Monitor aerators, pumps, feeders, and failure-risk signals.</div></div>
      <div className="actions"><select className="btn secondary" value={farmId} onChange={e=>setFarmId(e.target.value)}>{farms.map(f=><option key={f.id} value={f.id}>{f.name}</option>)}</select><button className="btn" onClick={runRisk}>AI Failure Risk</button></div></div>
    <div className="grid two">
      <div className="panel"><h3>Equipment</h3><table className="table"><thead><tr><th>Name</th><th>Type</th><th>Status</th><th></th></tr></thead><tbody>
        {items.map((e:any)=><tr key={e.id}><td>{e.name}</td><td>{e.type}</td><td><span className={`badge ${e.status==='ACTIVE'?'ok':e.status==='MAINTENANCE'?'warn':'danger'}`}>{e.status}</span></td><td><button className="btn secondary" onClick={()=>select(e)}>View</button></td></tr>)}
      </tbody></table></div>
      <div className="panel"><h3>Telemetry / Risk</h3>
        {!selected && <div className="muted">Select equipment.</div>}
        {selected && <div className="stack"><div className="pill">{selected.name} ({selected.type})</div><div className="pill">Status: {selected.status}</div></div>}
        {risk && <div className="hero-note" style={{marginTop:12}}><b>Failure risk:</b> {risk.failureRiskLevel} (score {risk.riskScore}, confidence {risk.confidence}). {risk.recommendation}</div>}
        <table className="table" style={{marginTop:12}}><thead><tr><th>Time</th><th>Metric</th><th>Value</th></tr></thead><tbody>
          {telemetry.map((t:any)=><tr key={t.id}><td className="small">{new Date(t.recordedAt).toLocaleString()}</td><td>{t.metric}</td><td>{t.value} {t.unit}</td></tr>)}{telemetry.length===0 && <tr><td colSpan={3} className="muted">No telemetry yet.</td></tr>}
        </tbody></table>
      </div>
    </div>
  </div>;
}
