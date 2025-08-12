<template>
  <div class="page">
    <div style="display:flex;align-items:center;justify-content:space-between;gap:12px;">
      <div>
        <div class="title">设备管理</div>
        <div class="subtitle">支持按房间筛选和控制不同类型设备</div>
      </div>
      <button class="btn-primary" @click="showAdd = !showAdd">添加设备</button>
    </div>

    <div v-if="showAdd" class="card" style="margin-top:12px;display:flex;gap:10px;align-items:center;">
      <input v-model="add.name" placeholder="设备名称" class="input" />
      <select v-model="add.type" class="input">
        <option value="light">智能灯</option>
        <option value="air_conditioner">空调</option>
        <option value="curtain">窗帘</option>
        <option value="socket">插座</option>
        <option value="sensor">传感器</option>
      </select>
      <select v-model.number="add.roomId" class="input">
        <option v-for="r in rooms" :key="r.id" :value="r.id">{{ r.name }}</option>
      </select>
      <input v-model="add.imageUrl" placeholder="图片URL(可空)" class="input" style="flex:1" />
      <button class="btn-primary" @click="doAdd">保存</button>
    </div>

    <div style="display:flex;gap:8px;margin-top:12px;align-items:center;">
      <span class="subtitle">房间筛选：</span>
      <select v-model.number="filterRoom" class="input" style="max-width:240px;">
        <option :value="undefined">全部</option>
        <option v-for="r in rooms" :key="r.id" :value="r.id">{{ r.name }}</option>
      </select>
    </div>

    <div style="display:grid;grid-template-columns:repeat(4,1fr);gap:16px;margin-top:16px;">
      <div v-for="d in devices" :key="d.id" class="card" style="display:flex;flex-direction:column;gap:8px;">
        <img :src="imageByType(d)" style="width:100%;height:140px;object-fit:cover;border-radius:8px" />
        <div style="display:flex;align-items:center;justify-content:space-between;">
          <div style="color:#fff;font-weight:600">{{ d.name }}</div>
          <span class="subtitle">{{ typeName(d.type) }}</span>
        </div>
        <div class="subtitle">房间：{{ roomName(d.roomId) }}</div>
        <div>
          <template v-if="d.type==='light'">
            <div style="display:flex;align-items:center;gap:8px;">
              <label><input type="checkbox" v-model="d.powerStatus" true-value="1" false-value="0" @change="syncPower(d)"/> 开关</label>
              <input type="range" min="0" max="100" :value="getLightBrightness(d)" @input="setLightBrightness(d, $event.target.value)" />
            </div>
          </template>
          <template v-else-if="d.type==='air_conditioner'">
            <div style="display:flex;align-items:center;gap:8px;flex-wrap:wrap;">
              <label><input type="checkbox" v-model="d.powerStatus" true-value="1" false-value="0" @change="syncPower(d)"/> 开关</label>
              <input type="range" min="16" max="30" :value="getAcTemp(d)" @input="setAcTemp(d, $event.target.value)" />
              <select :value="getAcMode(d)" @change="setAcMode(d, $event.target.value)">
                <option value="cool">制冷</option>
                <option value="heat">制热</option>
                <option value="auto">自动</option>
              </select>
            </div>
          </template>
          <template v-else-if="d.type==='curtain'">
            <div style="display:flex;align-items:center;gap:8px;">
              <label><input type="checkbox" v-model="d.powerStatus" true-value="1" false-value="0" @change="syncPower(d)"/> 开关</label>
              <input type="range" min="0" max="100" :value="getCurtainOpen(d)" @input="setCurtainOpen(d, $event.target.value)" />
            </div>
          </template>
          <template v-else-if="d.type==='socket'">
            <label><input type="checkbox" v-model="d.powerStatus" true-value="1" false-value="0" @change="syncPower(d)"/> 开关</label>
          </template>
          <template v-else>
            <div class="subtitle">温度 {{ sensorTemp(d) }}℃ | 湿度 {{ sensorHum(d) }}%</div>
          </template>
        </div>
      </div>
    </div>
  </div>
</template>
<script setup>
import { ref, reactive, onMounted, watchEffect } from 'vue'
import { listRooms, listDevices, addDevice, controlDevice } from '../api'

const rooms = ref([])
const devices = ref([])
const filterRoom = ref()
const showAdd = ref(false)
const add = reactive({ name:'', type:'light', roomId: undefined, imageUrl: '' })

const load = async () => {
  const [rRes, dRes] = await Promise.all([listRooms(), listDevices(filterRoom.value)])
  rooms.value = rRes.data.data
  devices.value = dRes.data.data
}

onMounted(load)

watchEffect(load)

const doAdd = async () => {
  if (!add.roomId) { alert('请选择房间'); return }
  await addDevice(add)
  showAdd.value = false
  Object.assign(add, {name:'', type:'light', roomId: undefined, imageUrl:''})
  load()
}

const syncPower = async (d) => {
  await controlDevice({ deviceId: d.id, action: d.powerStatus ? 'power_on' : 'power_off' })
}

const syncProp = async (d) => {
  await controlDevice({ deviceId: d.id, action: 'set_property', properties: JSON.stringify(JSON.parse(d.properties || '{}')) })
}

const imageByType = (d) => d.imageUrl || ({
  light: 'https://picsum.photos/400/240?category=lights',
  air_conditioner:'https://picsum.photos/400/240?category=appliance',
  curtain:'https://picsum.photos/400/240?category=interior',
  socket:'https://picsum.photos/400/240?category=electronics',
  sensor:'https://picsum.photos/400/240?category=tech'
}[d.type] || 'https://picsum.photos/400/240')

const typeName = (t) => ({ light:'智能灯', air_conditioner:'空调', curtain:'窗帘', socket:'插座', sensor:'传感器' }[t]||t)
const roomName = (id) => rooms.value.find(r=>r.id===id)?.name || '未知'

const getLightBrightness = (d) => {
  const props = JSON.parse(d.properties||'{}');
  return props.brightness ?? 50;
}
const setLightBrightness = (d, value) => {
  const props = JSON.parse(d.properties||'{}');
  props.brightness = parseInt(value);
  d.properties = JSON.stringify(props);
  syncProp(d);
}
const getAcTemp = (d) => {
  const props = JSON.parse(d.properties||'{}');
  return props.temperature ?? 26;
}
const setAcTemp = (d, value) => {
  const props = JSON.parse(d.properties||'{}');
  props.temperature = parseInt(value);
  d.properties = JSON.stringify(props);
  syncProp(d);
}
const getAcMode = (d) => {
  const props = JSON.parse(d.properties||'{}');
  return props.mode || 'cool';
}
const setAcMode = (d, value) => {
  const props = JSON.parse(d.properties||'{}');
  props.mode = value;
  d.properties = JSON.stringify(props);
  syncProp(d);
}
const getCurtainOpen = (d) => {
  const props = JSON.parse(d.properties||'{}');
  return props.openness ?? 50;
}
const setCurtainOpen = (d, value) => {
  const props = JSON.parse(d.properties||'{}');
  props.openness = parseInt(value);
  d.properties = JSON.stringify(props);
  syncProp(d);
}
const sensorTemp = d => (JSON.parse(d.properties||'{}').temperature ?? '-')
const sensorHum = d => (JSON.parse(d.properties||'{}').humidity ?? '-')
</script>
<style scoped>
.input{padding:10px 12px;border-radius:10px;border:1px solid rgba(255,255,255,.1);background:rgba(255,255,255,.06);color:#fff;}
</style>