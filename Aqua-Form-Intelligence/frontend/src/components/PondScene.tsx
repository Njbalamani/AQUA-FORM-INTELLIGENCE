import { Canvas } from "@react-three/fiber";
import { OrbitControls, Html } from "@react-three/drei";
function Water({level=0.6}:{level?:number}){
  return <mesh position={[0, level-0.5, 0]}>
    <boxGeometry args={[3.6, level, 2.6]} />
    <meshStandardMaterial color={level>0.8?"#2aa7d6":"#1f8fb8"} transparent opacity={0.65} />
  </mesh>;
}
function Fish({x,y,z}:{x:number;y:number;z:number}){
  return <mesh position={[x,y,z]}>
    <sphereGeometry args={[0.09,16,16]} />
    <meshStandardMaterial color="#ffb86b" />
  </mesh>;
}
export default function PondScene({alerts=0}:{alerts?:number}){
  const fish = Array.from({length:10}).map((_,i)=>({x:-1.2+(i%5)*0.6,y:0.15+((i%2)*0.15),z:-0.6+(Math.floor(i/5))*0.8}));
  return <div style={{height:280,borderRadius:12,overflow:"hidden",background:"#081a24",border:"1px solid #1f4357"}}>
    <Canvas camera={{position:[4,3,4], fov:45}}>
      <ambientLight intensity={0.8} />
      <directionalLight position={[5,5,5]} intensity={1.2} />
      <mesh position={[0,-0.2,0]}>
        <boxGeometry args={[4,0.2,3]} />
        <meshStandardMaterial color="#6b7f88" />
      </mesh>
      <mesh position={[0,0.45,0]}>
        <boxGeometry args={[4.1,1.2,3.1]} />
        <meshStandardMaterial color="#6f8a95" wireframe />
      </mesh>
      <Water level={alerts>0?0.75:0.62} />
      {fish.map((f,i)=><Fish key={i} {...f} />)}
      <Html position={[-1.8,1.2,0]}><div style={{background:"#102b38cc",padding:"6px 8px",borderRadius:8,border:"1px solid #2a6078",fontSize:12,color:"#d9f3ff"}}>Pond A {alerts>0?"? Alert":"? Normal"}</div></Html>
      <OrbitControls enablePan={false} />
    </Canvas>
  </div>;
}
