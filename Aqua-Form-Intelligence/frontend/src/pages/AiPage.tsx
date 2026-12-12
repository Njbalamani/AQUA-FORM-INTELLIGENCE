import { useEffect, useState } from "react";
import { getAiHistory, getAudit } from "../api";
export default function AiPage(){
  const [history,setHistory]=useState<any[]>([]); const [audit,setAudit]=useState<any[]>([]);
  useEffect(()=>{ getAiHistory().then(setHistory).catch(console.error); getAudit().then(setAudit).catch(console.error); },[]);
  return <div>
    <div className="topbar"><div><h2>AI Insights & Audit</h2><div className="sub">Model outputs, advisory recommendations, and system audit trail.</div></div></div>
    <div className="panel" style={{marginBottom:16}}>
      <h3>AI Model Card / Guardrails</h3>
      <div className="stack">
        <div className="pill">Models: baseline statistical/heuristic + image heuristic (demo) ? versioned and replaceable by trained models.</div>
        <div className="pill">Fish-health image output is a <b>screening indicator, not a diagnosis</b>.</div>
        <div className="pill">Feeding recommendations require <b>authorized personnel review</b> before action.</div>
        <div className="pill">Simulated data is labeled <code>simulated=true</code> in sensor readings and MQTT payloads.</div>
      </div>
    </div>
    <div className="grid two">
      <div className="panel"><h3>AI Prediction History</h3><table className="table"><thead><tr><th>Time</th><th>Model</th><th>Type</th><th>Confidence</th></tr></thead><tbody>
        {history.map((h:any)=><tr key={h.id}><td className="small">{new Date(h.createdAt).toLocaleString()}</td><td>{h.modelName}</td><td>{h.predictionType}</td><td>{h.confidence}</td></tr>)}{history.length===0 && <tr><td colSpan={4} className="muted">No AI history yet.</td></tr>}
      </tbody></table></div>
      <div className="panel"><h3>Audit Log</h3><table className="table"><thead><tr><th>Time</th><th>Action</th><th>Entity</th><th>Ref</th></tr></thead><tbody>
        {audit.map((a:any)=><tr key={a.id}><td className="small">{new Date(a.createdAt).toLocaleString()}</td><td>{a.action}</td><td>{a.entityType}</td><td className="small muted">{a.entityId}</td></tr>)}{audit.length===0 && <tr><td colSpan={4} className="muted">No audit events yet.</td></tr>}
      </tbody></table></div>
    </div>
  </div>;
}
