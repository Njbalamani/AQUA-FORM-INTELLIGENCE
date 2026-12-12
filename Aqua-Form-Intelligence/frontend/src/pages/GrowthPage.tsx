import { useEffect, useState } from "react";
import { listBatches, listGrowth, addGrowth, listHarvests, addHarvest, aiGrowth, aiHarvest, getEconomics } from "../api";
import { LineChart, Line, XAxis, YAxis, Tooltip, ResponsiveContainer, CartesianGrid } from "recharts";
export default function GrowthPage(){
  const [batches,setBatches]=useState<any[]>([]); const [batchId,setBatchId]=useState(""); const [growth,setGrowth]=useState<any[]>([]); const [harvests,setHarvests]=useState<any[]>([]);
  const [g,setG]=useState<any>({averageWeightG:"",averageLengthCm:"",sampleSize:"",biomassKg:""}); const [h,setH]=useState<any>({totalWeightKg:"",quantityHarvested:"",revenueAmount:"",destination:""});
  const [pred,setPred]=useState<any>(null); const [hPred,setHPred]=useState<any>(null); const [econ,setEcon]=useState<any>(null);
  async function load(bid?:string){ const bs=await listBatches(); setBatches(bs); const id=bid||bs[0]?.id||""; setBatchId(id); if(id){ setGrowth(await listGrowth(id)); setHarvests(await listHarvests(id)); setEcon(await getEconomics(id)); } }
  useEffect(()=>{ load().catch(console.error); },[]);
  useEffect(()=>{ if(batchId){ listGrowth(batchId).then(setGrowth); listHarvests(batchId).then(setHarvests); getEconomics(batchId).then(setEcon);} },[batchId]);
  const chart=growth.slice().reverse().map((x:any)=>({date:new Date(x.measuredAt).toLocaleDateString(), weight:x.averageWeightG||0}));
  async function addG(e:any){ e.preventDefault(); await addGrowth({batch:{id:batchId}, averageWeightG:+g.averageWeightG||null, averageLengthCm:+g.averageLengthCm||null, sampleSize:+g.sampleSize||null, biomassKg:+g.biomassKg||null}); setG({averageWeightG:"",averageLengthCm:"",sampleSize:"",biomassKg:""}); setGrowth(await listGrowth(batchId)); }
  async function addH(e:any){ e.preventDefault(); await addHarvest({batch:{id:batchId}, totalWeightKg:+h.totalWeightKg||null, quantityHarvested:+h.quantityHarvested||null, revenueAmount:+h.revenueAmount||null, destination:h.destination}); setH({totalWeightKg:"",quantityHarvested:"",revenueAmount:"",destination:""}); setHarvests(await listHarvests(batchId)); setEcon(await getEconomics(batchId)); }
  return <div>
    <div className="topbar"><div><h2>Growth & Harvest</h2><div className="sub">Track biomass growth, harvest outcomes, and production economics.</div></div>
      <div className="actions"><select className="btn secondary" value={batchId} onChange={e=>setBatchId(e.target.value)}>{batches.map(b=><option key={b.id} value={b.id}>{b.batchCode}</option>)}</select>
      <button className="btn secondary" onClick={async()=>setPred(await aiGrowth({batchId,horizonDays:30}))}>AI Growth</button><button className="btn" onClick={async()=>setHPred(await aiHarvest({batchId}))}>AI Harvest</button></div></div>
    <div className="grid cards">
      {[['Revenue',econ?`$${Number(econ.revenue||0).toFixed(0)}`:'-'],['Feed cost',econ?`$${Number(econ.feedCost||0).toFixed(0)}`:'-'],['Margin',econ?`$${Number(econ.margin||0).toFixed(0)}`:'-'],['FCR',econ?Number(econ.fcr||0).toFixed(2):'-'],['Harvest kg',econ?Number(econ.harvestKg||0).toFixed(1):'-'],['Feed kg',econ?Number(econ.feedKg||0).toFixed(1):'-']].map(([l,v])=>(<div className="card" key={String(l)}><div className="label">{l}</div><div className="value">{v as any}</div></div>))}
    </div>
    <div className="grid two">
      <div className="panel"><h3>Growth Trend</h3><div style={{height:280}}><ResponsiveContainer width="100%" height="100%"><LineChart data={chart}><CartesianGrid stroke="#1f4357" strokeDasharray="3 3"/><XAxis dataKey="date" stroke="#9ec2d6"/><YAxis stroke="#9ec2d6"/><Tooltip/><Line type="monotone" dataKey="weight" stroke="#4db7ff" dot={false}/></LineChart></ResponsiveContainer></div>
        {pred && <div className="hero-note">Growth forecast (30d): {pred.predictedWeightG} g, biomass {pred.predictedBiomassKg} kg, confidence {pred.confidence}. {pred.explanation}</div>}
        {hPred && <div className="hero-note" style={{marginTop:10}}>Harvest forecast: {hPred.predictedHarvestDate||'n/a'} / readiness {hPred.readiness} / yield {hPred.predictedYieldKg} kg. {hPred.explanation}</div>}
      </div>
      <div className="panel"><h3>Add Growth Sample</h3>
        <form onSubmit={addG} className="stack"><div className="form-row"><div className="field"><label>Avg weight (g)</label><input value={g.averageWeightG} onChange={e=>setG({...g,averageWeightG:e.target.value})}/></div><div className="field"><label>Avg length (cm)</label><input value={g.averageLengthCm} onChange={e=>setG({...g,averageLengthCm:e.target.value})}/></div><div className="field"><label>Sample size</label><input value={g.sampleSize} onChange={e=>setG({...g,sampleSize:e.target.value})}/></div><div className="field"><label>Biomass (kg)</label><input value={g.biomassKg} onChange={e=>setG({...g,biomassKg:e.target.value})}/></div></div><button className="btn">Save Growth Sample</button></form>
        <h3 style={{marginTop:16}}>Record Harvest</h3>
        <form onSubmit={addH} className="stack"><div className="form-row"><div className="field"><label>Total weight (kg)</label><input value={h.totalWeightKg} onChange={e=>setH({...h,totalWeightKg:e.target.value})}/></div><div className="field"><label>Qty</label><input value={h.quantityHarvested} onChange={e=>setH({...h,quantityHarvested:e.target.value})}/></div><div className="field"><label>Revenue</label><input value={h.revenueAmount} onChange={e=>setH({...h,revenueAmount:e.target.value})}/></div><div className="field"><label>Destination</label><input value={h.destination} onChange={e=>setH({...h,destination:e.target.value})}/></div></div><button className="btn secondary">Save Harvest</button></form>
      </div>
    </div>
    <div className="grid two" style={{marginTop:16}}>
      <div className="panel"><h3>Growth Records</h3><table className="table"><thead><tr><th>Date</th><th>Avg weight (g)</th><th>Biomass (kg)</th><th>Sample</th></tr></thead><tbody>{growth.map((r:any)=><tr key={r.id}><td className="small">{new Date(r.measuredAt).toLocaleString()}</td><td>{r.averageWeightG}</td><td>{r.biomassKg}</td><td>{r.sampleSize}</td></tr>)}</tbody></table></div>
      <div className="panel"><h3>Harvest Records</h3><table className="table"><thead><tr><th>Date</th><th>Weight (kg)</th><th>Qty</th><th>Revenue</th></tr></thead><tbody>{harvests.map((r:any)=><tr key={r.id}><td className="small">{new Date(r.harvestedAt).toLocaleString()}</td><td>{r.totalWeightKg}</td><td>{r.quantityHarvested}</td><td>{r.revenueAmount}</td></tr>)}</tbody></table></div>
    </div>
  </div>;
}
