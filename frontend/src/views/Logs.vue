<template>
  <div class="page">
    <div class="title">操作日志</div>
    <div class="subtitle">记录设备状态变更</div>

    <div class="card" style="margin-top:16px;">
      <table style="width:100%;border-collapse:collapse;color:#ddd">
        <thead>
          <tr style="text-align:left;color:#9ca3af">
            <th style="padding:8px 6px">时间</th>
            <th style="padding:8px 6px">设备</th>
            <th style="padding:8px 6px">类型</th>
            <th style="padding:8px 6px">内容</th>
            <th style="padding:8px 6px">结果</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="l in logs" :key="l.id" style="border-top:1px solid rgba(255,255,255,.06)">
            <td style="padding:8px 6px">{{ l.createTime }}</td>
            <td style="padding:8px 6px">{{ l.deviceId || '-' }}</td>
            <td style="padding:8px 6px">{{ typeName(l.operationType) }}</td>
            <td style="padding:8px 6px">{{ l.operationContent }}</td>
            <td style="padding:8px 6px">{{ l.result ? '成功' : '失败' }}</td>
          </tr>
        </tbody>
      </table>
    </div>
  </div>
</template>
<script setup>
import { ref, onMounted } from 'vue'
import { listLogs } from '../api'

const logs = ref([])
const load = async () => {
  const { data } = await listLogs()
  logs.value = data.data || []
}

onMounted(load)

const typeName = (t) => ({ device_control:'设备控制', scene_execute:'场景执行' }[t]||t)
</script>