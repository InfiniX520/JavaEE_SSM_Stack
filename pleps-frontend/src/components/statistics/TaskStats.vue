<script setup>
/**
 * 任务完成统计组件
 * 显示任务完成率环形图和状态分布
 */
import { ref, watch, onMounted, onUnmounted, computed } from 'vue'
import * as echarts from 'echarts'

const props = defineProps({
  overview: {
    type: Object,
    default: null
  },
  loading: {
    type: Boolean,
    default: false
  }
})

const chartRef = ref(null)
let chartInstance = null

// 图表配色
const chartColors = {
  success: '#5d9c7c',    // 青玉绿 - 已完成
  primary: '#4a6fa5',    // 靛蓝 - 进行中
  gray: '#8c8c8c'        // 墨灰 - 待办
}

// 计算任务数据
const taskData = computed(() => {
  if (!props.overview) {
    return { total: 0, completed: 0, rate: 0 }
  }
  return {
    total: props.overview.totalTasks || 0,
    completed: props.overview.completedTasks || 0,
    rate: props.overview.taskCompletionRate || 0
  }
})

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
  
  const completed = taskData.value.completed
  const remaining = taskData.value.total - completed
  
  const option = {
    tooltip: {
      trigger: 'item',
      formatter: '{b}: {c} ({d}%)'
    },
    legend: {
      orient: 'horizontal',
      bottom: 0,
      textStyle: { color: '#5a5a5a', fontSize: 12 }
    },
    series: [
      {
        name: '任务统计',
        type: 'pie',
        radius: ['50%', '70%'],
        center: ['50%', '45%'],
        avoidLabelOverlap: false,
        itemStyle: {
          borderRadius: 4,
          borderColor: '#faf8f5',
          borderWidth: 2
        },
        label: {
          show: true,
          position: 'center',
          formatter: () => {
            return `{rate|${taskData.value.rate}%}\n{label|完成率}`
          },
          rich: {
            rate: {
              fontSize: 24,
              fontWeight: 'bold',
              color: chartColors.success,
              fontFamily: '"Source Han Serif SC", "Noto Serif SC", serif'
            },
            label: {
              fontSize: 12,
              color: '#8c8c8c',
              padding: [4, 0, 0, 0]
            }
          }
        },
        emphasis: {
          label: { show: true }
        },
        labelLine: { show: false },
        data: [
          { value: completed, name: '已完成', itemStyle: { color: chartColors.success } },
          { value: remaining, name: '未完成', itemStyle: { color: chartColors.gray } }
        ]
      }
    ]
  }
  
  chartInstance.setOption(option)
}

// 处理窗口大小变化
function handleResize() {
  chartInstance?.resize()
}

// 监听数据变化
watch(() => props.overview, () => {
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
  <div class="task-stats-container" v-loading="loading">
    <div class="stats-header">
      <span class="stats-title">任务统计</span>
    </div>
    <div ref="chartRef" class="stats-chart"></div>
    <div class="stats-summary">
      <div class="summary-item">
        <span class="summary-label">总任务</span>
        <span class="summary-value">{{ taskData.total }}</span>
      </div>
      <div class="summary-item">
        <span class="summary-label">已完成</span>
        <span class="summary-value" style="color: #5d9c7c;">{{ taskData.completed }}</span>
      </div>
    </div>
  </div>
</template>

<style lang="scss" scoped>
.task-stats-container {
  background: var(--paper-cream, #f5f2eb);
  border-radius: 8px;
  padding: 16px;
  border: 1px solid var(--border-color, #e8e4dc);
  height: 100%;
}

.stats-header {
  margin-bottom: 12px;
}

.stats-title {
  font-size: 16px;
  font-weight: 600;
  color: var(--ink-black, #2c2c2c);
  font-family: "Source Han Serif SC", "Noto Serif SC", serif;
}

.stats-chart {
  width: 100%;
  height: 200px;
}

.stats-summary {
  display: flex;
  justify-content: center;
  gap: 32px;
  margin-top: 8px;
}

.summary-item {
  text-align: center;
}

.summary-label {
  display: block;
  font-size: 12px;
  color: var(--ink-light, #8c8c8c);
  margin-bottom: 4px;
}

.summary-value {
  font-size: 18px;
  font-weight: 600;
  color: var(--ink-black, #2c2c2c);
}

// 响应式
@media (max-width: 768px) {
  .stats-chart {
    height: 180px;
  }
}
</style>
