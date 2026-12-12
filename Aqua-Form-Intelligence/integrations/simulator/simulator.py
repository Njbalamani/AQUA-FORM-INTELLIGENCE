import os, time, json, random, uuid, requests
from datetime import datetime, timezone
import paho.mqtt.client as mqtt

BROKER=os.getenv('MQTT_BROKER','localhost')
PORT=int(os.getenv('MQTT_PORT','1883'))
USER=os.getenv('MQTT_USERNAME','aquafarm_device')
PASS=os.getenv('MQTT_PASSWORD','change-me')
BACKEND=os.getenv('BACKEND_URL','http://localhost:8080')
FARM_NAME=os.getenv('SIM_FARM_NAME','BlueDelta Aquafarm')
ADMIN_USER=os.getenv('SIM_ADMIN_USER','admin')
ADMIN_PASS=os.getenv('SIM_ADMIN_PASS','Admin@123')

def log(*a): print('[simulator]', *a, flush=True)

def backend_login():
    for i in range(30):
        try:
            r=requests.post(f'{BACKEND}/api/auth/login', json={'username':ADMIN_USER,'password':ADMIN_PASS}, timeout=5)
            if r.ok: return r.json()['token']
            log('login failed', r.status_code, r.text)
        except Exception as e:
            log('waiting for backend...', e)
        time.sleep(3)
    raise RuntimeError('backend not available')

def get_or_create_sensor(token):
    h={'Authorization': f'Bearer {token}', 'Content-Type':'application/json'}
    farms=requests.get(f'{BACKEND}/api/farms', headers=h, timeout=10).json()
    farm = next((f for f in farms if f.get('name')==FARM_NAME), farms[0] if farms else None)
    if not farm:
        farm=requests.post(f'{BACKEND}/api/farms', headers=h, json={'name':FARM_NAME,'location':'Simulated','description':'Simulated farm'}, timeout=10).json()
    ponds=requests.get(f'{BACKEND}/api/ponds?farmId={farm["id"]}', headers=h, timeout=10).json()
    pond = ponds[0] if ponds else None
    sensors=requests.get(f'{BACKEND}/api/water-quality/sensors?farmId={farm["id"]}', headers=h, timeout=10).json()
    sim = next((s for s in sensors if s.get('deviceId')=='pond-a-multiprobe-01'), None)
    if sim and sim.get('deviceId'):
        # no token stored; register a fresh sim sensor for reliable auth
        pass
    # register dedicated simulator sensor
    dev_id = 'sim-pond-a-01'
    existing = next((s for s in sensors if s.get('deviceId')==dev_id), None)
    if existing:
        # cannot recover token; create a new one
        dev_id = f'sim-pond-a-{uuid.uuid4().hex[:6]}'
    payload={'farmId':farm['id'],'deviceId':dev_id,'sensorType':'MULTI','unit':'various','simulated':True}
    if pond: payload['pondId']=pond['id']
    r=requests.post(f'{BACKEND}/api/water-quality/sensors', headers=h, json=payload, timeout=10)
    r.raise_for_status()
    data=r.json()
    log('registered sensor', dev_id)
    return data['sensor']['deviceId'], data['deviceToken'], farm['id'], (pond['id'] if pond else None)

def main():
    token = backend_login()
    device_id, device_token, farm_id, pond_id = get_or_create_sensor(token)
    client = mqtt.Client(mqtt.CallbackAPIVersion.VERSION2, client_id=f'simulator-{uuid.uuid4().hex[:6]}')
    client.username_pw_set(USER, PASS)
    for i in range(30):
        try:
            client.connect(BROKER, PORT, 60); break
        except Exception as e:
            log('mqtt connect retry...', e); time.sleep(2)
    client.loop_start()
    log('publishing simulated telemetry as', device_id)
    # baseline values
    state={'temperature':28.0,'ph':7.4,'dissolved_oxygen':6.2,'salinity':1.2,'turbidity':12.0,'ammonia':0.08}
    while True:
        ts=datetime.now(timezone.utc).isoformat()
        # random walk
        state['temperature']=max(18,min(36,state['temperature']+random.uniform(-0.3,0.35)))
        state['ph']=max(5.5,min(9.5,state['ph']+random.uniform(-0.08,0.08)))
        state['dissolved_oxygen']=max(1.0,min(10.0,state['dissolved_oxygen']+random.uniform(-0.25,0.2)))
        state['salinity']=max(0,min(40,state['salinity']+random.uniform(-0.1,0.1)))
        state['turbidity']=max(0,min(120,state['turbidity']+random.uniform(-1.5,1.8)))
        state['ammonia']=max(0,min(2.0,state['ammonia']+random.uniform(-0.02,0.03)))
        # occasional anomaly
        if random.random() < 0.05:
            k=random.choice(list(state.keys()))
            if k=='ammonia': state[k]=min(2.0,state[k]+0.6)
            elif k=='dissolved_oxygen': state[k]=max(1.0,state[k]-2.5)
            elif k=='ph': state[k]+=random.choice([-1.2,1.2])
            log('injecting anomaly for', k)
        for metric, value in state.items():
            msg={'type':'water_quality','deviceId':device_id,'deviceToken':device_token,'metric':metric,'value':round(value,3),
                 'unit':{'temperature':'C','ph':'pH','dissolved_oxygen':'mg/L','salinity':'ppt','turbidity':'NTU','ammonia':'mg/L'}[metric],
                 'recordedAt':ts,'simulated':True}
            topic=f"aquafarm/telemetry/{device_id}/{metric}"
            client.publish(topic, json.dumps(msg), qos=1)
        log('published telemetry batch', {k:round(v,2) for k,v in state.items()})
        time.sleep(10)

if __name__=='__main__':
    main()
