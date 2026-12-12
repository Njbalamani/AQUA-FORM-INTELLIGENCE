import { NavLink, Route, Routes, Navigate, useNavigate } from "react-router-dom";
import { useEffect, useState } from "react";
import { getUser, clearToken } from "./api";
import LoginPage from "./pages/LoginPage";
import DashboardPage from "./pages/DashboardPage";
import FarmsPage from "./pages/FarmsPage";
import WaterPage from "./pages/WaterPage";
import HealthPage from "./pages/HealthPage";
import FeedingPage from "./pages/FeedingPage";
import GrowthPage from "./pages/GrowthPage";
import EquipmentPage from "./pages/EquipmentPage";
import AiPage from "./pages/AiPage";

function Shell({children}:{children:any}){
  const nav = useNavigate();
  const user = getUser();
  return <div className="app">
    <aside className="sidebar">
      <div className="brand"><div className="logo">AF</div><div><h1>AquaFarm Intelligence</h1><p>Smart aquaculture platform</p></div></div>
      <nav className="nav">
        <NavLink to="/">Dashboard</NavLink>
        <NavLink to="/farms">Farm & Batches</NavLink>
        <NavLink to="/water">Water Quality & IoT</NavLink>
        <NavLink to="/health">Fish Health</NavLink>
        <NavLink to="/feeding">Feeding</NavLink>
        <NavLink to="/growth">Growth & Harvest</NavLink>
        <NavLink to="/equipment">Equipment</NavLink>
        <NavLink to="/ai">AI Insights</NavLink>
      </nav>
      <div style={{marginTop:24}} className="panel">
        <div className="small muted">Signed in as</div>
        <div style={{marginTop:6,fontWeight:600}}>{user?.fullName||"User"}</div>
        <div className="small muted">{user?.role}</div>
        <button className="btn secondary" style={{marginTop:12,width:"100%"}} onClick={()=>{clearToken(); nav("/login");}}>Sign out</button>
      </div>
      <div className="small muted" style={{marginTop:16,lineHeight:1.5}}>AI outputs are decision-support only and require human review.</div>
    </aside>
    <main className="main">{children}</main>
  </div>;
}

function Guard({children}:{children:any}){
  const user = getUser();
  if(!user) return <Navigate to="/login" replace />;
  return <Shell>{children}</Shell>;
}

export default function App(){
  return <Routes>
    <Route path="/login" element={<LoginPage/>} />
    <Route path="/" element={<Guard><DashboardPage/></Guard>} />
    <Route path="/farms" element={<Guard><FarmsPage/></Guard>} />
    <Route path="/water" element={<Guard><WaterPage/></Guard>} />
    <Route path="/health" element={<Guard><HealthPage/></Guard>} />
    <Route path="/feeding" element={<Guard><FeedingPage/></Guard>} />
    <Route path="/growth" element={<Guard><GrowthPage/></Guard>} />
    <Route path="/equipment" element={<Guard><EquipmentPage/></Guard>} />
    <Route path="/ai" element={<Guard><AiPage/></Guard>} />
    <Route path="*" element={<Navigate to="/" replace />} />
  </Routes>;
}
