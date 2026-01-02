<script setup>
/**
 * 专注趋势图组件
 * 使用 ECharts 折线图/柱状图，支持日/周/月视图切换
 */
import { ref, watch, onMounted, onUnmounted, computed } from 'vue'
import * as echarts from 'echarts'

const props = defineProps({
  dailyData: {
    type: Array,
    default: () => []
  },
  weeklyData: {
    type: Object,
    default: null
  },
  monthlyData: {
    type: Object,
    default: null
  },
  loading: {
    type: Boolean,
    default: false
  }
})

const emit = defineEmits(['period-change'])

const chartRef = ref(null)
let chartInstance = null
const currentPeriod = ref('daily')

// 周期选项
const periodOptions = [
  { value: 'daily', label: '日' },
  { value: 'weekly', label: '周' },
  { value: 'monthly', label: '月' }
]

// 图表配色
const chartColors = {
  primary: '#4a6fa5',    // 靛蓝 - 专注时长
  danger: '#c45c4a'      // 朱砂红 - 番茄数
}

// 获取最近7天的日期
function getRecentDates(days = 7) {
  const dates = []
  const today = new Date()
  for (let i = days - 1; i >= 0; i--) {
    const date = new Date(today)
    date.setDate(date.getDate() - i)
    dates.push(date.toISOString().split('T')[0])
  }
  return dates
}

// 根据日期获取数据
function getDataByDate(date) {
  if (!props.dailyData || props.dailyData.length === 0) {
    return { focusMinutes: 0, pomodoroCount: 0 }
  }
  const item = props.dailyData.find(d => d.date === date)
  return item || { focusMinutes: 0, pomodoroCount: 0 }
}

// 格式化日期显示
function formatDateLabel(date) {
  const d = new Date(date)
  return `${d.getMonth() + 1}/${d.getDate()}`
}

// 初始化图表
function initChart() {
  if (!chartRef.value) return
  chartInstance = echarts.init(chartRef.value)
  updateChart()
  window.addEventListener('resize', handleResize)
}

// 更新图表
function updateChart() {
  if (!chartInstance) return
  
  const dates = getRecentDates(7)
  const focusData = dates.map(date => getDataByDate(date).focusMinutes || 0)
  const pomodoroData = dates.map(date => getDataByDate(date).pomodoroCount || 0)
  const labels = dates.map(formatDateLabel)
  
  const option = {
    tooltip: {
      trigger: 'axis',
      axisPointer: { type: 'shadow' },
      formatter: (params) => {
        let result = `<div style="font-weight: 600; margin-bottom: 4px;">${params[0].axisValue}</div>`
        params.forEach(p => {
          const unit = p.seriesName === '专注时长' ? '分钟' : '个'
          result += `<div>${p.marker} ${p.seriesName}: ${p.value}${unit}</div>`
        })
        return result
      }
    },
    legend: {
      data: ['专注时长', '番茄数'],
      bottom: 0,
      textStyle: { color: '#5a5a5a', fontSize: 12 }
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '15%',
      top: '10%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: labels,
      axisLine: { lineStyle: { color: '#e8e4dc' } },
      axisLabel: { color: '#8c8c8c', fontSize: 11 }
    },
    yAxis: [
      {
        type: 'value',
        name: '时长(分钟)',
        nameTextStyle: { color: '#8c8c8c', fontSize: 11 },
        axisLine: { show: false },
        splitLine: { lineStyle: { color: '#e8e4dc', type: 'dashed' } },
        axisLabel: { color: '#8c8c8c', fontSize: 11 }
      },
      {
        type: 'value',
        name: '番茄数',
        nameTextStyle: { color: '#8c8c8c', fontSize: 11 },
        axisLine: { show: false },
        splitLine: { show: false },
        axisLabel: { color: '#8c8c8c', fontSize: 11 }
      }
    ],
    series: [
      {
        name: '专注时长',
        type: 'line',
        smooth: true,
        data: focusData,
        itemStyle: { color: chartColors.primary },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: chartColors.primary + '40' },
            { offset: 1, color: chartColors.primary + '05' }
          ])
        }
      },
      {
        name: '番茄数',
        type: 'bar',
        yAxisIndex: 1,
        data: pomodoroData,
        itemStyle: { color: chartColors.danger, borderRadius: [4, 4, 0, 0] },
        barWidth: '40%'
      }
    ]
  }
  
  chartInstance.setOption(option)
}

// 处理窗口大小变化
function handleResize() {
  chartInstance?.resize()
}

// 切换周期
function changePeriod(period) {
  currentPeriod.value = period
  emit('period-change', period)
  updateChart()
}

// 监听数据变化
watch(() => props.dailyData, () => {
  updateChart()
}, { deep: true })

onMounted(() => {
  initChart()
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  chartInstance?.dispose()
})
</script>

<template>
  <div class="trend-container" v-loading="loading">
    <div class="trend-header">
      <span class="trend-title">专注趋势</span>
      <div class="period-selector">
        <el-button-group size="small">
          <el-button 
            v-for="opt in periodOptions" 
            :key="opt.value"
            :type="currentPeriod === opt.value ? 'primary' : ''"
            @click="changePeriod(opt.value)"
          >
            {{ opt.label }}
          </el-button>
        </el-button-group>
      </div>
    </div>
    <div ref="chartRef" class="trend-chart"></div>
  </div>
</template>

<style lang="scss" scoped>
.trend-container {
  background: var(--paper-cream, #f5f2eb);
  border-radius: 8px;
  padding: 16px;
  border: 1px solid var(--border-color, #e8e4dc);
  height: 100%;
}

.trend-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.trend-title {
  font-size: 16px;
  font-weight: 600;
  color: var(--ink-black, #2c2c2c);
  font-family: "Source Han Serif SC", "Noto Serif SC", serif;
}

.trend-chart {
  width: 100%;
  height: 250px;
}

// 响应式
@media (max-width: 768px) {
  .trend-chart {
    height: 200px;
  }
}
</style>
