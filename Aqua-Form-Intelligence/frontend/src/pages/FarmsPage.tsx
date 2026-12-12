import { useEffect, useState } from "react";
import { listFarms, listPonds, listTanks, listBatches, api } from "../api";
export default function FarmsPage(){
  const [farms,setFarms]=useState<any[]>([]); const [ponds,setPonds]=useState<any[]>([]); const [tanks,setTanks]=useState<any[]>([]); const [batches,setBatches]=useState<any[]>([]);
  const [farm,setFarm]=useState<any>({name:"",location:"",description:""});
  async function load(){ const f=await listFarms(); setFarms(f); setPonds(await listPonds()); setTanks(await listTanks()); setBatches(await listBatches()); }
  useEffect(()=>{ load().catch(console.error); },[]);
  async function addFarm(e:any){ e.preventDefault(); await api('/api/farms',{method:'POST',body:JSON.stringify(farm)}); setFarm({name:"",location:"",description:""}); load(); }
  return <div>
    <div className="topbar"><div><h2>Farm & Batches</h2><div className="sub">Manage farms, ponds, tanks, species batches, and lifecycle records.</div></div></div>
    <div className="grid two">
      <div className="panel"><h3>Register Farm</h3>
        <form onSubmit={addFarm}>
          <div className="form-row"><div className="field"><label>Name</label><input value={farm.name} onChange={e=>setFarm({...farm,name:e.target.value})} required/></div>
          <div className="field"><label>Location</label><input value={farm.location} onChange={e=>setFarm({...farm,location:e.target.value})}/></div>
          <div className="field" style={{gridColumn:'span 2'}}><label>Description</label><input value={farm.description} onChange={e=>setFarm({...farm,description:e.target.value})}/></div></div>
          <button className="btn">Add Farm</button>
        </form>
        <h3 style={{marginTop:18}}>Farms</h3>
        <table className="table"><thead><tr><th>Name</th><th>Location</th><th>Description</th></tr></thead><tbody>
          {farms.map((f:any)=><tr key={f.id}><td>{f.name}</td><td>{f.location}</td><td className="small muted">{f.description}</td></tr>)}
        </tbody></table>
      </div>
      <div className="panel"><h3>Summary</h3>
        <div className="stack">
          <div className="pill">Ponds: {ponds.length}</div><div className="pill">Tanks: {tanks.length}</div><div className="pill">Batches: {batches.length}</div>
          <div className="hero-note">Use API endpoints for full CRUD (ponds/tanks/species/employees). UI shows key management and live records.</div>
        </div>
      </div>
    </div>
    <div className="grid two" style={{marginTop:16}}>
      <div className="panel"><h3>Ponds</h3><table className="table"><thead><tr><th>Name</th><th>Farm</th><th>Area m?</th><th>Status</th></tr></thead><tbody>
        {ponds.map((p:any)=><tr key={p.id}><td>{p.name}</td><td>{p.farm?.name}</td><td>{p.areaM2??'-'}</td><td><span className="badge ok">{p.status}</span></td></tr>)}
      </tbody></table></div>
      <div className="panel"><h3>Stocking Batches</h3><table className="table"><thead><tr><th>Code</th><th>Species</th><th>Qty</th><th>Status</th></tr></thead><tbody>
        {batches.map((b:any)=><tr key={b.id}><td>{b.batchCode}</td><td>{b.species?.commonName}</td><td>{b.quantity}</td><td><span className="badge info">{b.status}</span></td></tr>)}
      </tbody></table></div>
    </div>
  </div>;
}
