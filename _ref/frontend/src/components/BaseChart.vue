<template>
  <div ref="chartRef" :style="{ height, width: '100%' }"></div>
</template>

<script setup>
import * as echarts from 'echarts'
import { onMounted, onBeforeUnmount, ref, watch } from 'vue'

const props = defineProps({
  option: { type: Object, required: true },
  height: { type: String, default: '320px' },
})

const chartRef = ref(null)
let chart = null

/* 统一图表皮肤：蓝白图纸 + 细线 + 单一信号蓝，避免各页面自己写颜色 */
const AXIS = {
  axisLine: { lineStyle: { color: '#d5e0ea', width: 1 } },
  axisTick: { show: false },
  axisLabel: { color: '#8a959e', fontSize: 11, letterSpacing: 0.5 },
  splitLine: { lineStyle: { color: '#edf3f9', width: 1, type: 'dashed' } },
  nameTextStyle: { color: '#8a959e', fontSize: 11 },
}

const withTheme = (option) => {
  const merged = {
    color: ['#1668b8', '#c7a253', '#5e6b76', '#0a3f72', '#4e9bd6'],
    textStyle: { color: '#55616b', fontFamily: 'inherit' },
    grid: { left: 8, right: 12, top: 28, bottom: 6, containLabel: true },
    tooltip: {
      backgroundColor: '#ffffff',
      borderColor: '#0d1319',
      borderWidth: 1,
      padding: [8, 10],
      textStyle: { color: '#0d1319', fontSize: 12 },
      extraCssText: 'border-radius:0;box-shadow:none;',
    },
    legend: { icon: 'roundRect', itemWidth: 10, itemHeight: 10, textStyle: { color: '#55616b' } },
    ...option,
  }
  merged.xAxis = Array.isArray(option.xAxis)
    ? option.xAxis.map((a) => ({ ...AXIS, ...a }))
    : { ...AXIS, ...(option.xAxis || {}) }
  merged.yAxis = Array.isArray(option.yAxis)
    ? option.yAxis.map((a) => ({ ...AXIS, ...a }))
    : { ...AXIS, ...(option.yAxis || {}) }
  ;(merged.series || []).forEach((s) => {
    s.lineStyle = { width: 1.5, ...(s.lineStyle || {}) }
    s.itemStyle = { borderWidth: 0, ...(s.itemStyle || {}) }
    if (s.type === 'line') s.symbolSize = s.symbolSize || 5
  })
  return merged
}

const render = () => {
  if (!chart) chart = echarts.init(chartRef.value)
  chart.setOption(withTheme(props.option), true)
}

const resize = () => chart && chart.resize()

onMounted(() => {
  render()
  window.addEventListener('resize', resize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', resize)
  if (chart) {
    chart.dispose()
    chart = null
  }
})

watch(() => props.option, render, { deep: true })
</script>
