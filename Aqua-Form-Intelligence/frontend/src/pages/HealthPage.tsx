import { useEffect, useState } from "react";
import { listBatches, listObservations, addObservation, uploadObservationImage, aiFishImage, listAssessments, listTreatments, addTreatment } from "../api";
export default function HealthPage(){
  const [batches,setBatches]=useState<any[]>([]); const [batchId,setBatchId]=useState(""); const [obs,setObs]=useState<any[]>([]);
  const [form,setForm]=useState<any>({notes:"",symptoms:"",mortalityCount:0,lesionPresent:false,behaviorNotes:""});
  const [file,setFile]=useState<File|null>(null); const [ai,setAi]=useState<any>(null); const [assessments,setAssessments]=useState<any[]>([]); const [treatments,setTreatments]=useState<any[]>([]);
  const [tForm,setTForm]=useState<any>({medication:"",dosage:"",reason:"",notes:""});
  async function load(bid?:string){ const bs=await listBatches(); setBatches(bs); const id=bid||bs[0]?.id||""; setBatchId(id); if(id){ setObs(await listObservations(id)); setAssessments(await listAssessments(id)); setTreatments(await listTreatments(id)); } }
  useEffect(()=>{ load().catch(console.error); },[]);
  useEffect(()=>{ if(batchId){ listObservations(batchId).then(setObs); listAssessments(batchId).then(setAssessments); listTreatments(batchId).then(setTreatments);} },[batchId]);
  async function submit(e:any){ e.preventDefault(); const payload={...form, mortalityCount:Number(form.mortalityCount||0), batch:{id:batchId}}; const saved=await addObservation(payload);
    if(file) await uploadObservationImage(saved.id, file); setForm({notes:"",symptoms:"",mortalityCount:0,lesionPresent:false,behaviorNotes:""}); setFile(null); load(batchId); }
  async function runImageAI(){ if(!file||!batchId) return alert('Select batch and image first'); const r=await aiFishImage(batchId,file); setAi(r); load(batchId); }
  async function submitTreatment(e:any){ e.preventDefault(); await addTreatment({...tForm, batch:{id:batchId}}); setTForm({medication:"",dosage:"",reason:"",notes:""}); load(batchId); }
  return <div>
    <div className="topbar"><div><h2>Fish Health & Observations</h2><div className="sub">Record observations, upload images, and run AI screening (decision support only).</div></div>
      <div className="actions"><select className="btn secondary" value={batchId} onChange={e=>setBatchId(e.target.value)}>{batches.map(b=><option key={b.id} value={b.id}>{b.batchCode} - {b.species?.commonName}</option>)}</select></div></div>
    <div className="grid two">
      <div className="panel"><h3>New Observation</h3>
        <form onSubmit={submit} className="stack">
          <div className="form-row"><div className="field"><label>Mortality count</label><input type="number" value={form.mortalityCount} onChange={e=>setForm({...form,mortalityCount:e.target.value})}/></div>
          <div className="field"><label>Lesion present</label><select value={String(form.lesionPresent)} onChange={e=>setForm({...form,lesionPresent:e.target.value==='true'})}><option value="false">No</option><option value="true">Yes</option></select></div>
          <div className="field" style={{gridColumn:'span 2'}}><label>Symptoms</label><input value={form.symptoms} onChange={e=>setForm({...form,symptoms:e.target.value})}/></div></div>
          <div className="field"><label>Behavior notes</label><input value={form.behaviorNotes} onChange={e=>setForm({...form,behaviorNotes:e.target.value})}/></div>
          <div className="field"><label>Notes</label><textarea value={form.notes} onChange={e=>setForm({...form,notes:e.target.value})}/></div>
          <div className="field"><label>Image (optional)</label><input type="file" accept="image/*" onChange={e=>setFile(e.target.files?.[0]||null)}/></div>
          <div style={{display:'flex',gap:10}}><button className="btn" type="submit">Save Observation</button><button type="button" className="btn secondary" onClick={runImageAI}>Run AI Image Screening</button></div>
        </form>
        {ai && <div className="hero-note" style={{marginTop:12}}><b>AI screening result (not diagnosis):</b> {ai.apparentCondition} ({ai.status}) confidence {ai.confidence}. {ai.recommendation}<div className="small muted" style={{marginTop:6}}>{ai.disclaimer}</div></div>}
      </div>
      <div className="panel"><h3>Treatment / Intervention</h3>
        <form onSubmit={submitTreatment} className="stack">
          <div className="field"><label>Medication / action</label><input value={tForm.medication} onChange={e=>setTForm({...tForm,medication:e.target.value})} required/></div>
          <div className="form-row"><div className="field"><label>Dosage</label><input value={tForm.dosage} onChange={e=>setTForm({...tForm,dosage:e.target.value})}/></div><div className="field" style={{gridColumn:'span 3'}}><label>Reason</label><input value={tForm.reason} onChange={e=>setTForm({...tForm,reason:e.target.value})}/></div></div>
          <div className="field"><label>Notes</label><textarea value={tForm.notes} onChange={e=>setTForm({...tForm,notes:e.target.value})}/></div>
          <button className="btn">Record Treatment</button>
        </form>
        <h3 style={{marginTop:16}}>Recent Treatments</h3>
        <table className="table"><thead><tr><th>Medication</th><th>Dosage</th><th>Reason</th></tr></thead><tbody>
          {treatments.map((t:any)=><tr key={t.id}><td>{t.medication}</td><td>{t.dosage}</td><td className="small muted">{t.reason}</td></tr>)}{treatments.length===0 && <tr><td colSpan={3} className="muted">No treatments recorded.</td></tr>}
        </tbody></table>
      </div>
    </div>
    <div className="grid two" style={{marginTop:16}}>
      <div className="panel"><h3>Observations</h3><table className="table"><thead><tr><th>Time</th><th>Mortality</th><th>Symptoms</th><th>Image</th></tr></thead><tbody>
        {obs.map((o:any)=><tr key={o.id}><td className="small">{o.observedAt?new Date(o.observedAt).toLocaleString():'-'}</td><td>{o.mortalityCount}</td><td className="small">{o.symptoms}</td><td className="small muted">{o.imagePath?'uploaded':'-'}</td></tr>)}
        {obs.length===0 && <tr><td colSpan={4} className="muted">No observations.</td></tr>}
      </tbody></table></div>
      <div className="panel"><h3>AI Health Assessments</h3><table className="table"><thead><tr><th>Time</th><th>Status</th><th>Condition</th><th>Confidence</th></tr></thead><tbody>
        {assessments.map((a:any)=><tr key={a.id}><td className="small">{a.assessedAt?new Date(a.assessedAt).toLocaleString():'-'}</td><td><span className={`badge ${a.status==='HIGH_RISK'?'danger':a.status==='POSSIBLE_DISEASE_RISK'?'warn':a.status==='INCONCLUSIVE'?'info':'ok'}`}>{a.status}</span></td><td>{a.apparentCondition}</td><td>{a.confidence}</td></tr>)}
        {assessments.length===0 && <tr><td colSpan={4} className="muted">No AI assessments yet.</td></tr>}
      </tbody></table></div>
    </div>
  </div>;
}
