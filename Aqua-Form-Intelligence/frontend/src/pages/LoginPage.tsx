import { useState } from "react";
import { useNavigate } from "react-router-dom";
import { login, setToken, setUser } from "../api";
export default function LoginPage(){
  const [username,setUsername]=useState("admin");
  const [password,setPassword]=useState("Admin@123");
  const [err,setErr]=useState(""); const [loading,setLoading]=useState(false);
  const nav=useNavigate();
  async function submit(e:any){ e.preventDefault(); setErr(""); setLoading(true);
    try{ const r:any = await login(username,password); setToken(r.token); setUser(r); nav("/"); }
    catch(e:any){ setErr(e.message||"Login failed"); } finally{setLoading(false);} }
  return <div className="login-wrap"><div className="login-card">
    <div className="brand" style={{marginBottom:10}}><div className="logo">AF</div><div><h1>AquaFarm Intelligence</h1><p>AI-powered aquaculture operations</p></div></div>
    <h2>Sign in</h2>
    <p>Manage farms, monitor water quality, and use AI decision support.</p>
    <div className="hero-note">Demo users: <b>admin / Admin@123</b> or <b>manager / Manager@123</b>. AI outputs are advisory only.</div>
    <form className="stack" style={{marginTop:16}} onSubmit={submit}>
      <div className="field"><label>Username</label><input value={username} onChange={e=>setUsername(e.target.value)} /></div>
      <div className="field"><label>Password</label><input type="password" value={password} onChange={e=>setPassword(e.target.value)} /></div>
      {err && <div className="badge danger">{err}</div>}
      <button className="btn" disabled={loading}>{loading?"Signing in...":"Sign in"}</button>
    </form>
  </div></div>;
}
