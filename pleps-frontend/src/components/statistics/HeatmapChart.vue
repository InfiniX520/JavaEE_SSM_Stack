<script setup>
/**
 * 学习热力图组件
 * 使用 ECharts calendar 图表，类似 GitHub 贡献图
 */
import { ref, watch, onMounted, onUnmounted } from 'vue'
import * as echarts from 'echarts'
import { ArrowLeft, ArrowRight } from '@element-plus/icons-vue'

const props = defineProps({
  data: {
    type: Array,
    default: () => []
  },
  year: {
    type: Number,
    default: () => new Date().getFullYear()
  },
  loading: {
    type: Boolean,
    default: false
  }
})

const emit = defineEmits(['year-change'])

const chartRef = ref(null)
let chartInstance = null

// 新中式墨色渐变配色
const heatmapColors = [
  '#f5f2eb',  // 无数据 - 宣纸色
  '#e8e4dc',  // 1级 - 淡墨
  '#c9c5bc',  // 2级
  '#8c8c8c',  // 3级 - 残墨
  '#5a5a5a',  // 4级 - 淡墨
  '#2c2c2c'   // 5级 - 浓墨
]

// 转换数据格式为 ECharts 需要的格式
function transformData() {
  if (!props.data || props.data.length === 0) {
    return []
  }
  return props.data.map(item => [
    item.date,
    item.focusMinutes || 0,
    item.pomodoroCount || 0
  ])
}

// 初始化图表
function initChart() {
  if (!chartRef.value) return
  
  chartInstance = echarts.init(chartRef.value)
  updateChart()
  
  // 监听窗口大小变化
  window.addEventListener('resize', handleResize)
}

// 更新图表
function updateChart() {
  if (!chartInstance) return
  
  const chartData = transformData()
  
  const option = {
    tooltip: {
      formatter: (params) => {
        if (!params.data || !params.data[0]) return ''
        const date = params.data[0]
        const minutes = params.data[1] || 0
        const pomodoros = params.data[2] || 0
        return `<div style="padding: 4px 8px;">
          <div style="font-weight: 600; margin-bottom: 4px;">${date}</div>
          <div>🍅 番茄: ${pomodoros}个</div>
          <div>⏱️ 时长: ${minutes}分钟</div>
        </div>`
      }
    },
    visualMap: {
      min: 0,
      max: 300,
      type: 'piecewise',
      pieces: [
        { min: 0, max: 0, color: heatmapColors[0], label: '无' },
        { min: 1, max: 60, color: heatmapColors[1], label: '1-60分钟' },
        { min: 61, max: 120, color: heatmapColors[2], label: '61-120分钟' },
        { min: 121, max: 180, color: heatmapColors[3], label: '121-180分钟' },
        { min: 181, max: 240, color: heatmapColors[4], label: '181-240分钟' },
        { min: 241, color: heatmapColors[5], label: '240分钟以上' }
      ],
      orient: 'horizontal',
      left: 'center',
      bottom: 0,
      textStyle: {
        color: '#5a5a5a',
        fontSize: 11
      }
    },
    calendar: {
      top: 50,
      left: 40,
      right: 40,
      cellSize: ['auto', 14],
      range: String(props.year),
      itemStyle: {
        borderWidth: 2,
        borderColor: '#faf8f5'
      },
      yearLabel: { show: false },
      dayLabel: {
        firstDay: 1,
        nameMap: ['日', '一', '二', '三', '四', '五', '六'],
        color: '#8c8c8c',
        fontSize: 11
      },
      monthLabel: {
        nameMap: 'cn',
        color: '#5a5a5a',
        fontSize: 12
      },
      splitLine: {
        show: false
      }
    },
    series: [{
      type: 'heatmap',
      coordinateSystem: 'calendar',
      data: chartData
    }]
  }
  
  chartInstance.setOption(option)
}

// 处理窗口大小变化
function handleResize() {
  chartInstance?.resize()
}

// 切换年份
function changeYear(delta) {
  emit('year-change', props.year + delta)
}

// 监听数据变化
watch(() => props.data, () => {
  updateChart()
}, { deep: true })

watch(() => props.year, () => {
  updateChart()
})

onMounted(() => {
  initChart()
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  chartInstance?.dispose()
})
</script>

<template>
  <div class="heatmap-container" v-loading="loading">
    <div class="heatmap-header">
      <span class="heatmap-title">学习热力图</span>
      <div class="year-selector">
        <el-button 
          :icon="ArrowLeft" 
          circle 
          size="small"
          @click="changeYear(-1)"
        />
        <span class="year-text">{{ year }}</span>
        <el-button 
          :icon="ArrowRight" 
          circle 
          size="small"
          @click="changeYear(1)"
          :disabled="year >= new Date().getFullYear()"
        />
      </div>
    </div>
    <div ref="chartRef" class="heatmap-chart"></div>
    <div v-if="!data || data.length === 0" class="empty-tip">
      暂无学习数据，开始你的第一个番茄钟吧 🍅
    </div>
  </div>
</template>

<style lang="scss" scoped>
.heatmap-container {
  background: var(--paper-cream, #f5f2eb);
  border-radius: 8px;
  padding: 16px;
  border: 1px solid var(--border-color, #e8e4dc);
}

.heatmap-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.heatmap-title {
  font-size: 16px;
  font-weight: 600;
  color: var(--ink-black, #2c2c2c);
  font-family: "Source Han Serif SC", "Noto Serif SC", serif;
}

.year-selector {
  display: flex;
  align-items: center;
  gap: 8px;
}

.year-text {
  font-size: 14px;
  font-weight: 600;
  color: var(--ink-gray, #5a5a5a);
  min-width: 50px;
  text-align: center;
}

.heatmap-chart {
  width: 100%;
  height: 180px;
}

.empty-tip {
  text-align: center;
  color: var(--ink-light, #8c8c8c);
  font-size: 14px;
  padding: 40px 0;
}

// 响应式
@media (max-width: 768px) {
  .heatmap-chart {
    height: 140px;
  }
}
</style>
