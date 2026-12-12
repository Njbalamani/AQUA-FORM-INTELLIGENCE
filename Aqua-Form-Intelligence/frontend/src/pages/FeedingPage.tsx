import { useEffect, useState } from "react";
import { listFarms, listBatches, listInventory, listSchedules, listConsumption, addConsumption, aiFeeding } from "../api";
export default function FeedingPage(){
  const [farms,setFarms]=useState<any[]>([]); const [batches,setBatches]=useState<any[]>([]); const [farmId,setFarmId]=useState(""); const [batchId,setBatchId]=useState("");
  const [inventory,setInventory]=useState<any[]>([]); const [schedules,setSchedules]=useState<any[]>([]); const [consumption,setConsumption]=useState<any[]>([]);
  const [form,setForm]=useState<any>({quantityKg:"",notes:""}); const [rec,setRec]=useState<any>(null);
  async function load(){ const fs=await listFarms(); setFarms(fs); const fid=fs[0]?.id||""; setFarmId(fid); const bs=await listBatches(fid); setBatches(bs); const bid=bs[0]?.id||""; setBatchId(bid);
    if(fid) setInventory(await listInventory(fid)); if(bid){ setSchedules(await listSchedules(bid)); setConsumption(await listConsumption(bid)); } }
  useEffect(()=>{ load().catch(console.error); },[]);
  useEffect(()=>{ if(farmId){ listBatches(farmId).then(setBatches); listInventory(farmId).then(setInventory);} },[farmId]);
  useEffect(()=>{ if(batchId){ listSchedules(batchId).then(setSchedules); listConsumption(batchId).then(setConsumption);} },[batchId]);
  async function submit(e:any){ e.preventDefault(); await addConsumption({batch:{id:batchId}, quantityKg:Number(form.quantityKg), notes:form.notes, simulated:false}); setForm({quantityKg:"",notes:""}); setConsumption(await listConsumption(batchId)); }
  async function recommend(){ if(!batchId) return; setRec(await aiFeeding({batchId})); }
  return <div>
    <div className="topbar"><div><h2>Feeding & Feed Inventory</h2><div className="sub">Track feed schedules, consumption, and AI feed recommendations (human review required).</div></div>
      <div className="actions"><select className="btn secondary" value={farmId} onChange={e=>setFarmId(e.target.value)}>{farms.map(f=><option key={f.id} value={f.id}>{f.name}</option>)}</select>
      <select className="btn secondary" value={batchId} onChange={e=>setBatchId(e.target.value)}>{batches.map(b=><option key={b.id} value={b.id}>{b.batchCode}</option>)}</select><button className="btn" onClick={recommend}>AI Feed Recommendation</button></div></div>
    {rec && <div className="hero-note" style={{marginBottom:16}}><b>Recommended feed:</b> {rec.recommendedKgPerDay} kg/day ({rec.perFeedingKg} kg/feeding). {rec.notes} <div className="small muted">Confidence {rec.confidence}. Requires authorized personnel review before operational use.</div></div>}
    <div className="grid two">
      <div className="panel"><h3>Record Feed Consumption</h3>
        <form onSubmit={submit} className="stack">
          <div className="field"><label>Quantity (kg)</label><input type="number" step="0.01" value={form.quantityKg} onChange={e=>setForm({...form,quantityKg:e.target.value})} required/></div>
          <div className="field"><label>Notes</label><input value={form.notes} onChange={e=>setForm({...form,notes:e.target.value})}/></div>
          <button className="btn">Save Consumption</button>
        </form>
        <h3 style={{marginTop:16}}>Feed Inventory</h3>
        <table className="table"><thead><tr><th>Name</th><th>Stock (kg)</th><th>Reorder</th><th>Cost/kg</th></tr></thead><tbody>
          {inventory.map((i:any)=><tr key={i.id}><td>{i.name}</td><td>{i.stockKg}</td><td>{i.reorderLevelKg}</td><td>{i.unitCostPerKg??'-'}</td></tr>)}{inventory.length===0 && <tr><td colSpan={4} className="muted">No inventory.</td></tr>}
        </tbody></table>
      </div>
      <div className="panel"><h3>Feeding Schedules</h3>
        <table className="table"><thead><tr><th>Time</th><th>Qty (kg)</th><th>Feed</th><th>Active</th></tr></thead><tbody>
          {schedules.map((s:any)=><tr key={s.id}><td>{s.feedTime}</td><td>{s.quantityKg}</td><td>{s.inventory?.name}</td><td>{s.active?'Yes':'No'}</td></tr>)}{schedules.length===0 && <tr><td colSpan={4} className="muted">No schedules.</td></tr>}
        </tbody></table>
        <h3 style={{marginTop:16}}>Recent Consumption</h3>
        <table className="table"><thead><tr><th>Time</th><th>Qty (kg)</th><th>Notes</th></tr></thead><tbody>
          {consumption.map((c:any)=><tr key={c.id}><td className="small">{c.fedAt?new Date(c.fedAt).toLocaleString():'-'}</td><td>{c.quantityKg}</td><td className="small muted">{c.notes}</td></tr>)}{consumption.length===0 && <tr><td colSpan={3} className="muted">No consumption records.</td></tr>}
        </tbody></table>
      </div>
    </div>
  </div>;
}
