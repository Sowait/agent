<template>
  <div class="page">
    <div class="title">场景模式</div>
    <div class="subtitle">一键触发预设场景</div>

    <div style="display:grid;grid-template-columns:repeat(4,1fr);gap:16px;margin-top:16px;">
      <div v-for="s in scenes" :key="s.id" class="card" style="display:flex;flex-direction:column;gap:8px;">
        <img :src="s.icon || 'https://picsum.photos/120/120?random=' + s.id" style="width:100%;height:140px;object-fit:cover;border-radius:8px" />
        <div style="display:flex;align-items:center;justify-content:space-between;">
          <div style="color:#fff;font-weight:600">{{ s.name }}</div>
          <button class="btn-primary" @click="exec(s)">一键执行</button>
        </div>
        <div class="subtitle">包含设备：{{ containDevices(s.actions) }}</div>
      </div>
    </div>
  </div>
</template>
<script setup>
import { ref, onMounted } from 'vue'
import { listScenes, executeScene } from '../api'

const scenes = ref([])
const load = async () => {
  const { data } = await listScenes()
  scenes.value = data.data
}

onMounted(load)

const exec = async (s) => {
  await executeScene({ sceneId: s.id })
  alert('场景执行完成')
}

const containDevices = (actions) => {
  try{ const arr = JSON.parse(actions||'[]'); return arr.length + ' 个' }catch(e){ return '未知' }
}
</script>