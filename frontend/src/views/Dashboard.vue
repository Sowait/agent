<template>
  <div class="page">
    <div class="title">概览</div>
    <div class="subtitle">快速总览当前家庭设备与场景</div>
    
    <!-- 统计卡片 -->
    <div style="display:grid;grid-template-columns:repeat(4,1fr);gap:16px;margin-top:16px;">
      <div class="card" style="height:120px;display:flex;flex-direction:column;justify-content:center;align-items:center;">
        <div style="font-size:32px;font-weight:700;color:var(--primary);">{{ stats.totalDevices }}</div>
        <div class="subtitle">设备总数</div>
      </div>
      <div class="card" style="height:120px;display:flex;flex-direction:column;justify-content:center;align-items:center;">
        <div style="font-size:32px;font-weight:700;color:#10b981;">{{ stats.onlineDevices }}</div>
        <div class="subtitle">在线设备</div>
      </div>
      <div class="card" style="height:120px;display:flex;flex-direction:column;justify-content:center;align-items:center;">
        <div style="font-size:32px;font-weight:700;color:#f59e0b;">{{ stats.totalScenes }}</div>
        <div class="subtitle">场景数量</div>
      </div>
      <div class="card" style="height:120px;display:flex;flex-direction:column;justify-content:center;align-items:center;">
        <div style="font-size:32px;font-weight:700;color:#8b5cf6;">{{ stats.totalRooms }}</div>
        <div class="subtitle">房间数量</div>
      </div>
    </div>
    
    <!-- 主要内容区域 -->
    <div style="display:grid;grid-template-columns:2fr 1fr;gap:16px;margin-top:16px;">
      <!-- 最近设备 -->
      <div class="card" style="height:360px;display:flex;flex-direction:column;">
        <div style="font-size:18px;font-weight:600;color:#fff;margin-bottom:16px;">最近使用的设备</div>
        <div style="flex:1;overflow-y:auto;">
          <div v-if="loading" class="skeleton" style="height:100%;"></div>
          <div v-else-if="recentDevices.length === 0" style="display:flex;align-items:center;justify-content:center;height:100%;color:var(--muted);">
            暂无设备数据
          </div>
          <div v-else style="display:grid;gap:12px;">
            <div v-for="device in recentDevices" :key="device.id" 
                 style="display:flex;align-items:center;gap:12px;padding:12px;background:rgba(255,255,255,0.05);border-radius:8px;">
              <div style="width:48px;height:48px;background:var(--primary);border-radius:8px;display:flex;align-items:center;justify-content:center;color:#fff;font-weight:600;">
                {{ getDeviceIcon(device.type) }}
              </div>
              <div style="flex:1;">
                <div style="color:#fff;font-weight:500;">{{ device.name }}</div>
                <div class="subtitle">{{ getTypeName(device.type) }} · {{ getRoomName(device.roomId) }}</div>
              </div>
              <div :style="{color: device.powerStatus ? '#10b981' : '#6b7280'}">
                {{ device.powerStatus ? '开启' : '关闭' }}
              </div>
            </div>
          </div>
        </div>
      </div>
      
      <!-- 快捷场景 -->
      <div class="card" style="height:360px;display:flex;flex-direction:column;">
        <div style="font-size:18px;font-weight:600;color:#fff;margin-bottom:16px;">快捷场景</div>
        <div style="flex:1;overflow-y:auto;">
          <div v-if="loading" class="skeleton" style="height:100%;"></div>
          <div v-else-if="scenes.length === 0" style="display:flex;align-items:center;justify-content:center;height:100%;color:var(--muted);">
            暂无场景数据
          </div>
          <div v-else style="display:grid;gap:12px;">
            <div v-for="scene in scenes" :key="scene.id" 
                 @click="executeScene(scene)"
                 style="padding:16px;background:rgba(255,255,255,0.05);border-radius:8px;cursor:pointer;transition:all 0.2s;"
                 @mouseover="$event.target.style.background='rgba(255,255,255,0.1)'"
                 @mouseout="$event.target.style.background='rgba(255,255,255,0.05)'">
              <div style="color:#fff;font-weight:500;margin-bottom:4px;">{{ scene.name }}</div>
              <div class="subtitle">{{ scene.description }}</div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { listDevices, listScenes, listRooms, executeScene as execScene } from '../api'

const loading = ref(true)
const stats = ref({
  totalDevices: 0,
  onlineDevices: 0,
  totalScenes: 0,
  totalRooms: 0
})
const recentDevices = ref([])
const scenes = ref([])
const rooms = ref([])

const loadData = async () => {
  try {
    loading.value = true
    const [devicesRes, scenesRes, roomsRes] = await Promise.all([
      listDevices(null),
      listScenes(),
      listRooms()
    ])
    
    const devices = devicesRes.data.data || []
    const scenesData = scenesRes.data.data || []
    const roomsData = roomsRes.data.data || []
    
    // 更新统计数据
    stats.value = {
      totalDevices: devices.length,
      onlineDevices: devices.filter(d => d.powerStatus).length,
      totalScenes: scenesData.length,
      totalRooms: roomsData.length
    }
    
    // 最近使用的设备（取前5个）
    recentDevices.value = devices.slice(0, 5)
    
    // 场景数据（取前4个）
    scenes.value = scenesData.slice(0, 4)
    
    // 房间数据
    rooms.value = roomsData
    
  } catch (error) {
    console.error('加载数据失败:', error)
  } finally {
    loading.value = false
  }
}

onMounted(loadData)

const getDeviceIcon = (type) => {
  const icons = {
    light: '💡',
    air_conditioner: '❄️',
    curtain: '🪟',
    socket: '🔌',
    sensor: '📡'
  }
  return icons[type] || '📱'
}

const getTypeName = (type) => {
  const names = {
    light: '智能灯',
    air_conditioner: '空调',
    curtain: '窗帘',
    socket: '插座',
    sensor: '传感器'
  }
  return names[type] || type
}

const getRoomName = (roomId) => {
  const room = rooms.value.find(r => r.id === roomId)
  return room ? room.name : '未知房间'
}

const executeScene = async (scene) => {
  try {
    await execScene({ sceneId: scene.id })
    alert(`场景"${scene.name}"执行成功！`)
    // 重新加载数据以更新设备状态
    loadData()
  } catch (error) {
    alert('场景执行失败，请稍后重试')
  }
}
</script>