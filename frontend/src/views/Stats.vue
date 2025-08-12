<template>
  <div class="page">
    <div class="title">数据统计</div>
    <div class="subtitle">设备使用时长（近一周）</div>

    <div class="card" style="height:420px;margin-top:16px;">
      <v-chart :option="option" autoresize style="height:100%"/>
    </div>
  </div>
</template>
<script setup>
import { ref, onMounted } from 'vue'
import { weekStats } from '../api'
import { use } from 'echarts/core'
import VChart from 'vue-echarts'
import { CanvasRenderer } from 'echarts/renderers'
import { LineChart } from 'echarts/charts'
import { TitleComponent, TooltipComponent, LegendComponent, GridComponent } from 'echarts/components'

use([CanvasRenderer, LineChart, TitleComponent, TooltipComponent, LegendComponent, GridComponent])

const option = ref({
  title: { text: '设备使用统计', textStyle: { color: '#fff' } },
  tooltip: { trigger: 'axis' },
  legend: { data: ['使用时长(分钟)'], textStyle: { color: '#fff' } },
  grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
  xAxis: { type: 'category', boundaryGap: false, data: [], axisLabel: { color: '#ddd' } },
  yAxis: { type: 'value', axisLabel: { color: '#ddd' } },
  series: [ { name: '使用时长(分钟)', type: 'line', data: [], smooth: true } ]
})

onMounted(async () => {
  const { data } = await weekStats()
  const sorted = (data.data || []).sort((a,b)=> new Date(a.date) - new Date(b.date))
  option.value.xAxis.data = sorted.map(i => i.date)
  option.value.series[0].data = sorted.map(i => i.usageDuration)
})
</script>